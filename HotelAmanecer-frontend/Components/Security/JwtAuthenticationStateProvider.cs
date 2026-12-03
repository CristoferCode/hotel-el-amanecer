using System.Security.Claims;
using HotelAmanecer.Components.Services;
using Microsoft.AspNetCore.Components;
using Microsoft.AspNetCore.Components.Authorization;

namespace HotelAmanecer.Components.Security;

public class JwtAuthenticationStateProvider : AuthenticationStateProvider
{
    private ClaimsPrincipal _currentUser =
        new ClaimsPrincipal(new ClaimsIdentity());

    private readonly AuthService _authService;
    private readonly NavigationManager _navigation;
    private DateTimeOffset? _sessionExpiresAt;

    public JwtAuthenticationStateProvider(
        AuthService authService,
        NavigationManager navigation)
    {
        _authService = authService;
        _navigation = navigation;
    }

    public override Task<AuthenticationState> GetAuthenticationStateAsync()
    {
        return Task.FromResult(new AuthenticationState(_currentUser));
    }

    public bool IsSessionExpired =>
        _currentUser.Identity?.IsAuthenticated == true &&
        _sessionExpiresAt.HasValue &&
        DateTimeOffset.UtcNow >= _sessionExpiresAt.Value;

    /// <summary>
    /// Tiempo restante de la sesión. Devuelve null cuando no hay sesión activa.
    /// </summary>
    public TimeSpan? RemainingSessionTime
    {
        get
        {
            if (_currentUser.Identity?.IsAuthenticated != true ||
                !_sessionExpiresAt.HasValue)
                return null;

            var remaining = _sessionExpiresAt.Value - DateTimeOffset.UtcNow;
            return remaining > TimeSpan.Zero ? remaining : TimeSpan.Zero;
        }
    }

    /// <summary>
    /// Marca al usuario como autenticado con sus perfiles de JHipster
    /// (ROLE_ADMIN, ROLE_RECEPCIONISTA, ROLE_CLIENTE...), que quedan como claims de rol.
    /// Así funcionan AuthorizeView Roles="..." y [RequiereRol(...)].
    /// </summary>
    public void MarkUserAsAuthenticated(string username, IEnumerable<string> roles)
    {
        var claims = new List<Claim> { new Claim(ClaimTypes.Name, username) };
        claims.AddRange(roles.Select(rol => new Claim(ClaimTypes.Role, rol)));

        var identity = new ClaimsIdentity(claims, authenticationType: "JWT");

        _currentUser = new ClaimsPrincipal(identity);
        _sessionExpiresAt = DateTimeOffset.UtcNow.AddSeconds(
            Math.Max(1, Settings.SessionTimeoutSeconds));

        NotifyAuthenticationStateChanged(GetAuthenticationStateAsync());
    }

    /// <summary>
    /// El usuario hizo algo (clic, tecla, scroll, navegación o llamada a la API):
    /// el tiempo de inactividad vuelve a empezar. La sesión solo se cierra si pasa
    /// Settings.SessionTimeoutSeconds sin ninguna actividad.
    /// </summary>
    public void RegistrarActividad()
    {
        if (_currentUser.Identity?.IsAuthenticated != true || !_sessionExpiresAt.HasValue)
            return;

        _sessionExpiresAt = DateTimeOffset.UtcNow.AddSeconds(
            Math.Max(1, Settings.SessionTimeoutSeconds));
    }

    public void ExpireSession()
    {
        if (_currentUser.Identity?.IsAuthenticated != true)
            return;

        _sessionExpiresAt = null;
        _authService.Logout();
        SetAnonymousUser();

        _navigation.NavigateTo("/login?expired=true");
    }

    public void MarkUserAsLoggedOut()
    {
        _sessionExpiresAt = null;
        _authService.Logout();
        SetAnonymousUser();
    }

    private void SetAnonymousUser()
    {
        _currentUser = new ClaimsPrincipal(new ClaimsIdentity());
        NotifyAuthenticationStateChanged(GetAuthenticationStateAsync());
    }
}
