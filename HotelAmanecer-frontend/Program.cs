using HotelAmanecer.Components;
using HotelAmanecer.Components.Security;
using HotelAmanecer.Components.Services;
using Microsoft.AspNetCore.Components.Authorization;

var builder = WebApplication.CreateBuilder(args);

// Servicios de Blazor
builder.Services.AddRazorComponents()
    .AddInteractiveServerComponents();

// HTTP Client
builder.Services.AddHttpClient();

// Servicio de autenticación con JHipster (POST /api/authenticate en el puerto 9999)
builder.Services.AddScoped<AuthService>();

// Cliente de la API REST de JHipster (agrega el token Bearer a cada petición)
builder.Services.AddScoped<ApiService>();

// Autorización de componentes Blazor
builder.Services.AddAuthorizationCore();
builder.Services.AddCascadingAuthenticationState();

builder.Services.AddScoped<JwtAuthenticationStateProvider>();
builder.Services.AddScoped<AuthenticationStateProvider>(
    serviceProvider => serviceProvider.GetRequiredService<JwtAuthenticationStateProvider>());

var app = builder.Build();

// Configuración HTTP
if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Error", createScopeForErrors: true);
    app.UseHsts();
}

app.UseStatusCodePagesWithReExecute(
    "/not-found",
    createScopeForStatusCodePages: true);

app.UseHttpsRedirection();
app.UseAntiforgery();

app.MapStaticAssets();

app.MapRazorComponents<App>()
    .AddInteractiveServerRenderMode();

app.Run();