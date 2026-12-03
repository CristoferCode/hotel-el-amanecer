namespace HotelAmanecer.Components.Security;

/// <summary>
/// Indica qué perfiles pueden ver una página. Lo valida RouteGuard.
/// Uso: @attribute [RequiereRol(Roles.Admin)]
/// (No se usa [Authorize] porque la sesión vive en el circuito de Blazor,
/// no en una cookie de ASP.NET Core.)
/// </summary>
[AttributeUsage(AttributeTargets.Class, AllowMultiple = false)]
public class RequiereRolAttribute : Attribute
{
    public string[] Roles { get; }

    public RequiereRolAttribute(params string[] roles)
    {
        Roles = roles;
    }
}
