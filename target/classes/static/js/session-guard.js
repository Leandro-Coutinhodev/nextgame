/**
 * Controle de sessão global.
 *
 * Em qualquer página que carregue este script, toda chamada de rede passa a
 * ser observada: se a API responder 401 (token inválido, usuário desativado
 * ou excluído), a sessão local é limpa e a pessoa é levada de volta ao login
 * imediatamente — sem esperar uma ação manual.
 *
 * Isso cobre tanto "um admin excluiu este usuário agora" quanto "o token
 * expirou": nos dois casos o próximo request autenticado falha com 401 no
 * back-end (ver JwtAuthFilter), e este script reage a isso no front-end.
 *
 * Só deve ser incluído em páginas que exigem login (dono, funcionário,
 * cliente, admin, checkout) — nunca nas páginas públicas (index, login,
 * cadastro), onde um 401 é esperado e não deve deslogar ninguém.
 */
(function () {
  const originalFetch = window.fetch.bind(window);

  window.fetch = async function (...args) {
    const response = await originalFetch(...args);
    if (response.status === 401) {
      forceSessionLogout();
    }
    return response;
  };

  function forceSessionLogout() {
    if (window.__ngLoggingOut) return; // evita disparar o redirecionamento mais de uma vez
    window.__ngLoggingOut = true;

    localStorage.removeItem('ng_token');
    localStorage.removeItem('ng_user');

    if (!window.location.pathname.startsWith('/login')) {
      window.location.href = '/login?sessao=expirada';
    }
  }

  window.ngForceSessionLogout = forceSessionLogout;
})();
