package com.nextgame.app.services;

import com.nextgame.app.dtos.BookingDto.*;
import com.nextgame.app.entities.*;
import com.nextgame.app.exceptions.BadRequestException;
import com.nextgame.app.exceptions.ForbiddenException;
import com.nextgame.app.exceptions.ResourceNotFoundException;
import com.nextgame.app.repositories.BookingRepository;
import com.nextgame.app.repositories.CourtRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CourtRepository courtRepository;
    private final ArenaService arenaService;

    private static final List<Booking.Status> ACTIVE_STATUSES =
            Arrays.asList(Booking.Status.PENDING, Booking.Status.CONFIRMED,
                          Booking.Status.PAID, Booking.Status.COMPLETED);

    // ── Criação ──────────────────────────────────────────────

    @Transactional
    public BookingResponse create(BookingRequest req, User client) {
        Court court = courtRepository.findById(req.getCourtId())
                .orElseThrow(() -> new ResourceNotFoundException("Quadra não encontrada"));

        if (!req.getEndTime().isAfter(req.getStartTime())) {
            throw new BadRequestException("Horário de término deve ser após o início");
        }

        // Verificação de conflito — equivalente à query overlap do backend original
        bookingRepository.findOverlapping(
                req.getCourtId(), req.getDate(), req.getStartTime(), req.getEndTime(), ACTIVE_STATUSES
        ).ifPresent(b -> { throw new BadRequestException("Horário já reservado"); });

        BigDecimal totalPrice = calculatePrice(court.getPricePerHour(), req.getStartTime(), req.getEndTime());

        Booking booking = Booking.builder()
                .arenaId(court.getArenaId())
                .courtId(court.getId())
                .clientId(client.getId())
                .date(req.getDate())
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .totalPrice(totalPrice)
                .status(Booking.Status.PENDING)
                .paymentMethod("pix")
                .paymentStatus(Booking.PaymentStatus.PENDING)
                .notes(req.getNotes())
                .build();

        return BookingResponse.from(bookingRepository.save(booking));
    }

    /** Cálculo de preço: horas arredondadas para cima, mínimo de 1 hora. */
    private BigDecimal calculatePrice(BigDecimal pricePerHour, LocalTime start, LocalTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        double hours = Math.max(1.0, Math.ceil(minutes / 60.0));
        return pricePerHour.multiply(BigDecimal.valueOf(hours));
    }

    // ── Consultas ────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<BookingResponse> findByClient(UUID clientId) {
        return bookingRepository.findByClientIdOrderByDateDescStartTimeDesc(clientId).stream()
                .map(BookingResponse::from)
                .collect(Collectors.toList());
    }

    /** Variante paginada — usada quando o front pede ?page= explicitamente. */
    @Transactional(readOnly = true)
    public com.nextgame.app.dtos.PageResponse<BookingResponse> findByClientPaged(
            UUID clientId, org.springframework.data.domain.Pageable pageable) {
        var page = bookingRepository.findByClientIdOrderByDateDescStartTimeDesc(clientId, pageable);
        return com.nextgame.app.dtos.PageResponse.from(page, BookingResponse::from);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findByArena(UUID arenaId, LocalDate date) {
        List<Booking> bookings = date != null
                ? bookingRepository.findByArenaIdAndDateOrderByStartTime(arenaId, date)
                : bookingRepository.findByArenaIdOrderByDateDescStartTimeDesc(arenaId);
        return bookings.stream().map(BookingResponse::from).collect(Collectors.toList());
    }

    /**
     * Variante paginada — só se aplica quando nenhuma data específica é filtrada,
     * já que a listagem por data (agenda do dia) normalmente é pequena o suficiente
     * para não precisar de paginação.
     */
    @Transactional(readOnly = true)
    public com.nextgame.app.dtos.PageResponse<BookingResponse> findByArenaPaged(
            UUID arenaId, org.springframework.data.domain.Pageable pageable) {
        var page = bookingRepository.findByArenaIdOrderByDateDescStartTimeDesc(arenaId, pageable);
        return com.nextgame.app.dtos.PageResponse.from(page, BookingResponse::from);
    }

    @Transactional(readOnly = true)
    public List<AvailabilitySlot> getAvailability(UUID courtId, LocalDate date) {
        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new ResourceNotFoundException("Quadra não encontrada"));
        Arena arena = arenaService.getOrThrow(court.getArenaId());

        List<Booking> dayBookings = bookingRepository.findByCourtIdAndDate(courtId, date).stream()
                .filter(b -> ACTIVE_STATUSES.contains(b.getStatus()))
                .collect(Collectors.toList());

        boolean pastDate = date.isBefore(LocalDate.now());

        List<AvailabilitySlot> slots = new ArrayList<>();
        LocalTime cursor = arena.getOpensAt();
        while (cursor.isBefore(arena.getClosesAt())) {
            final LocalTime slotStart = cursor;
            LocalTime slotEnd = cursor.plusHours(1);

            boolean busy = dayBookings.stream().anyMatch(b ->
                    slotStart.isBefore(b.getEndTime()) && slotEnd.isAfter(b.getStartTime()));

            slots.add(AvailabilitySlot.builder()
                    .time(slotStart.toString())
                    .available(!busy && !pastDate)
                    .build());

            cursor = slotEnd;
        }
        return slots;
    }

    /**
     * Reagenda uma reserva para nova data/horário, reaplicando a checagem de
     * conflito e recalculando o preço. Só permitido enquanto não estiver paga.
     */
    @Transactional
    public BookingResponse reschedule(UUID id, RescheduleRequest req, User requester) {
        Booking booking = getOrThrow(id);

        boolean isClient = requester.getRole() == User.Role.CLIENT;
        if (isClient && !booking.getClientId().equals(requester.getId())) {
            throw new ForbiddenException("Esta reserva não pertence a você");
        }
        if (booking.getPaymentStatus() == Booking.PaymentStatus.PAID) {
            throw new BadRequestException("Reservas já pagas não podem ser reagendadas — cancele e crie uma nova");
        }
        if (booking.getStatus() == Booking.Status.CANCELLED || booking.getStatus() == Booking.Status.COMPLETED) {
            throw new BadRequestException("Esta reserva não pode mais ser reagendada");
        }
        if (!req.getEndTime().isAfter(req.getStartTime())) {
            throw new BadRequestException("Horário de término deve ser após o início");
        }

        bookingRepository.findOverlapping(
                booking.getCourtId(), req.getDate(), req.getStartTime(), req.getEndTime(), ACTIVE_STATUSES
        ).filter(b -> !b.getId().equals(booking.getId()))
         .ifPresent(b -> { throw new BadRequestException("Horário já reservado"); });

        Court court = courtRepository.findById(booking.getCourtId())
                .orElseThrow(() -> new ResourceNotFoundException("Quadra não encontrada"));

        booking.setDate(req.getDate());
        booking.setStartTime(req.getStartTime());
        booking.setEndTime(req.getEndTime());
        booking.setTotalPrice(calculatePrice(court.getPricePerHour(), req.getStartTime(), req.getEndTime()));
        booking.setStatus(Booking.Status.PENDING);

        return BookingResponse.from(bookingRepository.save(booking));
    }

    // ── Alteração de status ─────────────────────────────────

    @Transactional
    public BookingResponse updateStatus(UUID id, Booking.Status newStatus, User requester) {
        Booking booking = getOrThrow(id);
        assertCanManage(booking, requester, newStatus);

        booking.setStatus(newStatus);
        if (newStatus == Booking.Status.PAID) {
            booking.setPaymentStatus(Booking.PaymentStatus.PAID);
        }
        return BookingResponse.from(bookingRepository.save(booking));
    }

    /** Cliente só pode cancelar; funcionário/dono/admin podem qualquer transição. */
    private void assertCanManage(Booking booking, User requester, Booking.Status newStatus) {
        boolean isClient = requester.getRole() == User.Role.CLIENT;
        if (isClient) {
            if (!booking.getClientId().equals(requester.getId())) {
                throw new ForbiddenException("Esta reserva não pertence a você");
            }
            if (newStatus != Booking.Status.CANCELLED) {
                throw new ForbiddenException("Cliente só pode cancelar a própria reserva");
            }
        }
        // ARENA_OWNER, EMPLOYEE e SUPER_ADMIN: liberado (validação fina de vínculo à arena
        // pode ser adicionada comparando arenaId com employerArenaId do funcionário).
    }

    // ── Divisão do pagamento (Pix + espécie) ────────────────

    /**
     * Define quanto o cliente quer pagar via Pix e quanto em espécie na arena.
     * A soma precisa ser exatamente igual ao total da reserva. Só pode ser
     * chamado antes de qualquer parte já ter sido paga.
     */
    @Transactional
    public BookingResponse definePaymentSplit(UUID bookingId, PaymentSplitRequest req, User client) {
        Booking booking = getOrThrow(bookingId);
        if (!booking.getClientId().equals(client.getId())) {
            throw new ForbiddenException("Esta reserva não pertence a você");
        }
        if (booking.getPixPaidAt() != null || booking.getCashConfirmedAt() != null) {
            throw new BadRequestException("Não é possível alterar a divisão após um pagamento já confirmado");
        }

        BigDecimal pix = req.getPixAmount() == null ? BigDecimal.ZERO : req.getPixAmount();
        BigDecimal cash = req.getCashAmount() == null ? BigDecimal.ZERO : req.getCashAmount();

        if (pix.compareTo(BigDecimal.ZERO) < 0 || cash.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Os valores não podem ser negativos");
        }
        BigDecimal sum = pix.add(cash);
        if (sum.compareTo(booking.getTotalPrice()) != 0) {
            throw new BadRequestException(
                    "A soma do Pix (R$ " + pix + ") e da espécie (R$ " + cash + ") precisa ser igual ao total da reserva (R$ " + booking.getTotalPrice() + ")");
        }

        booking.setPixAmount(pix);
        booking.setCashAmount(cash);
        booking.setPaymentMethod(cash.compareTo(BigDecimal.ZERO) == 0 ? "pix"
                : pix.compareTo(BigDecimal.ZERO) == 0 ? "especie" : "misto");

        return BookingResponse.from(bookingRepository.save(booking));
    }

    // ── PIX (simulado) ───────────────────────────────────────

    @Transactional
    public PixResponse generatePix(UUID bookingId, User client) {
        Booking booking = getOrThrow(bookingId);
        if (!booking.getClientId().equals(client.getId())) {
            throw new ForbiddenException("Esta reserva não pertence a você");
        }

        // Se o cliente nunca definiu um split, mantém o comportamento original: 100% no Pix.
        if (booking.getPixAmount() == null && booking.getCashAmount() == null) {
            booking.setPixAmount(booking.getTotalPrice());
            booking.setCashAmount(BigDecimal.ZERO);
        }

        BigDecimal pixAmount = booking.getPixAmount();
        if (pixAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Nenhum valor foi destinado ao Pix nesta reserva");
        }

        String paymentId = "PIX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        booking.setPaymentId(paymentId);
        bookingRepository.save(booking);

        // Payload único: cobre apenas a parte destinada ao Pix, nunca o total quando há espécie.
        String payload = "00020126580014BR.GOV.BCB.PIX0136" + paymentId +
                "5204000053039865406" + pixAmount + "5802BR5910NEXTGAME6009CAMETA62070503***6304";

        boolean hasCashPending = booking.getCashAmount() != null
                && booking.getCashAmount().compareTo(BigDecimal.ZERO) > 0;

        return PixResponse.builder()
                .paymentId(paymentId)
                .pixKey("nextgame@pix.com.br")
                .qrCodePayload(payload)
                .amount(pixAmount)
                .totalPrice(booking.getTotalPrice())
                .cashAmount(booking.getCashAmount())
                .hasCashPending(hasCashPending)
                .build();
    }

    @Transactional
    public BookingResponse confirmPix(UUID bookingId, User client) {
        Booking booking = getOrThrow(bookingId);
        if (!booking.getClientId().equals(client.getId())) {
            throw new ForbiddenException("Esta reserva não pertence a você");
        }

        booking.setPixPaidAt(java.time.Instant.now());
        recomputePaymentStatus(booking);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    // ── Espécie (confirmado por funcionário/dono na arena) ──

    /**
     * Funcionário ou dono confirma que recebeu, na arena, o valor em espécie
     * referente a esta reserva.
     */
    @Transactional
    public BookingResponse confirmCashPayment(UUID bookingId, User staff) {
        Booking booking = getOrThrow(bookingId);
        if (staff.getRole() == User.Role.CLIENT) {
            throw new ForbiddenException("Apenas funcionários ou o dono da arena podem confirmar pagamento em espécie");
        }
        BigDecimal cash = booking.getCashAmount();
        if (cash == null || cash.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Esta reserva não tem valor em espécie a confirmar");
        }
        if (booking.getCashConfirmedAt() != null) {
            throw new BadRequestException("O pagamento em espécie já havia sido confirmado");
        }

        booking.setCashConfirmedAt(java.time.Instant.now());
        booking.setCashConfirmedBy(staff.getId());
        recomputePaymentStatus(booking);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    /** Recalcula paymentStatus/status considerando as duas partes (Pix e espécie). */
    private void recomputePaymentStatus(Booking booking) {
        BigDecimal pix = booking.getPixAmount() != null ? booking.getPixAmount() : BigDecimal.ZERO;
        BigDecimal cash = booking.getCashAmount() != null ? booking.getCashAmount() : BigDecimal.ZERO;
        boolean pixDone = pix.compareTo(BigDecimal.ZERO) == 0 || booking.getPixPaidAt() != null;
        boolean cashDone = cash.compareTo(BigDecimal.ZERO) == 0 || booking.getCashConfirmedAt() != null;

        if (pixDone && cashDone) {
            booking.setPaymentStatus(Booking.PaymentStatus.PAID);
            booking.setStatus(Booking.Status.PAID);
        } else if (booking.getPixPaidAt() != null || booking.getCashConfirmedAt() != null) {
            booking.setPaymentStatus(Booking.PaymentStatus.PARTIALLY_PAID);
            booking.setStatus(Booking.Status.CONFIRMED);
        }
    }

    /** Usado pela tela de checkout para exibir o valor total antes do cliente escolher o split. */
    @Transactional(readOnly = true)
    public BookingResponse findByIdForClient(UUID id, User client) {
        Booking booking = getOrThrow(id);
        if (!booking.getClientId().equals(client.getId())) {
            throw new ForbiddenException("Esta reserva não pertence a você");
        }
        return BookingResponse.from(booking);
    }

    @Transactional(readOnly = true)
    public Booking getOrThrow(UUID id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada"));
    }
}
