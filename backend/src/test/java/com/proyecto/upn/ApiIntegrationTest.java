package com.proyecto.upn;

import com.jayway.jsonpath.JsonPath;

import com.proyecto.upn.entity.Laboratorio;
import com.proyecto.upn.entity.Usuario;
import com.proyecto.upn.repository.LaboratorioRepository;
import com.proyecto.upn.repository.UsuarioRepository;
import com.proyecto.upn.service.UsuarioService;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiIntegrationTest {

    private static final String PASSWORD = "PruebaApi2026!";

    private static final String LOGIN = "/api/auth/login";
    private static final String REGISTRO = "/api/usuarios/registro";
    private static final String LABORATORIOS = "/api/laboratorios";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LaboratorioRepository laboratorioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String codigoUnico() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);
    }

    private Usuario crearUsuario(String rol) {

        String username = "api_" + codigoUnico();

        return usuarioService.registrar(
                "Usuario de prueba API",
                username,
                username + "@example.com",
                PASSWORD,
                rol);
    }

    private String credenciales(String username, String password) {

        return """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted(username, password);
    }

    /*
     * Obtiene un token mediante el endpoint real de login.
     * No utiliza autenticación simulada.
     */
    private String iniciarSesion(Usuario usuario) throws Exception {

        String respuesta = mvc.perform(
                        post(LOGIN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(credenciales(
                                        usuario.getUsername(),
                                        PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(respuesta, "$.accessToken");
    }

    private String datosLaboratorio(
            String codigo,
            String nombre,
            String ubicacion) {

        return """
                {
                    "codigo": "%s",
                    "nombre": "%s",
                    "ubicacion": "%s"
                }
                """.formatted(codigo, nombre, ubicacion);
    }

    @Test
    void loginCorrectoDevuelveTokenYDatosDelUsuario() throws Exception {

        Usuario usuario = crearUsuario("ADMIN");

        mvc.perform(
                        post(LOGIN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(credenciales(
                                        usuario.getUsername(),
                                        PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").isNumber())
                .andExpect(jsonPath("$.usuarioId")
                        .value(usuario.getId().intValue()))
                .andExpect(jsonPath("$.username")
                        .value(usuario.getUsername()))
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void loginConPasswordIncorrectoDevuelve401() throws Exception {

        Usuario usuario = crearUsuario("RESPONSABLE");

        mvc.perform(
                        post(LOGIN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(credenciales(
                                        usuario.getUsername(),
                                        "Incorrecta2026!")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje")
                        .value("Credenciales incorrectas"));
    }

    @Test
    void endpointProtegidoSinTokenDevuelve401() throws Exception {

        mvc.perform(get(LABORATORIOS))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensaje")
                        .value("Debes iniciar sesión con un token válido"));
    }

    @Test
    void tokenInvalidoDevuelve401() throws Exception {

        mvc.perform(
                        get(LABORATORIOS)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer token-invalido"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensaje")
                        .value("Debes iniciar sesión con un token válido"));
    }

    @Test
    void responsablePuedeConsultarPeroNoCrearLaboratorios()
            throws Exception {

        Usuario responsable = crearUsuario("RESPONSABLE");
        String token = iniciarSesion(responsable);

        mvc.perform(
                        get(LABORATORIOS)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token))
                .andExpect(status().isOk());

        String codigo = "LAB-" + codigoUnico();

        mvc.perform(
                        post(LABORATORIOS)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(datosLaboratorio(
                                        codigo,
                                        "Laboratorio no autorizado",
                                        "Pabellón A")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.mensaje")
                        .value("No tienes permiso para esta operación"));

        assertFalse(
                laboratorioRepository.findAll()
                        .stream()
                        .anyMatch(lab -> codigo.equals(lab.getCodigo())));
    }

    @Test
    void administradorRealizaCrudHttpYSeCompruebaPersistencia()
            throws Exception {

        Usuario administrador = crearUsuario("ADMIN");
        String token = iniciarSesion(administrador);

        String codigo = "LAB-" + codigoUnico();

        // POST: registra mediante HTTP.
        String respuesta = mvc.perform(
                        post(LABORATORIOS)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(datosLaboratorio(
                                        codigo,
                                        "Laboratorio API",
                                        "Pabellón A")))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.codigo").value(codigo))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number idRespuesta = JsonPath.read(respuesta, "$.id");
        Long id = idRespuesta.longValue();

        // Comprueba que el registro existe en la persistencia.
        Laboratorio registrado = laboratorioRepository
                .findById(id)
                .orElseThrow();

        assertEquals(codigo, registrado.getCodigo());
        assertEquals("Laboratorio API", registrado.getNombre());

        // GET: consulta por ID.
        mvc.perform(
                        get(LABORATORIOS + "/" + id)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Laboratorio API"));

        // PUT: modifica mediante HTTP.
        mvc.perform(
                        put(LABORATORIOS + "/" + id)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(datosLaboratorio(
                                        codigo,
                                        "Laboratorio API actualizado",
                                        "Pabellón B")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ubicacion").value("Pabellón B"));

        Laboratorio actualizado = laboratorioRepository
                .findById(id)
                .orElseThrow();

        assertEquals(
                "Laboratorio API actualizado",
                actualizado.getNombre());

        assertEquals("Pabellón B", actualizado.getUbicacion());

        // DELETE: elimina mediante HTTP.
        mvc.perform(
                        delete(LABORATORIOS + "/" + id)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        assertFalse(laboratorioRepository.existsById(id));

        // GET posterior: el recurso ya no existe.
        mvc.perform(
                        get(LABORATORIOS + "/" + id)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void laboratorioInvalidoDevuelve400ConErroresPorCampo()
            throws Exception {

        Usuario administrador = crearUsuario("ADMIN");
        String token = iniciarSesion(administrador);

        mvc.perform(
                        post(LABORATORIOS)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "codigo": "",
                                            "nombre": "",
                                            "ubicacion": ""
                                        }
                                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists())
                .andExpect(jsonPath("$.campos.codigo").exists())
                .andExpect(jsonPath("$.campos.nombre").exists())
                .andExpect(jsonPath("$.campos.ubicacion").exists());
    }

    @Test
    void laboratorioDuplicadoDevuelve409() throws Exception {

        Usuario administrador = crearUsuario("ADMIN");
        String token = iniciarSesion(administrador);

        String codigo = "LAB-" + codigoUnico();

        String datos = datosLaboratorio(
                codigo,
                "Laboratorio duplicado",
                "Pabellón A");

        mvc.perform(
                        post(LABORATORIOS)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(datos))
                .andExpect(status().isCreated());

        mvc.perform(
                        post(LABORATORIOS)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(datos))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").exists());

        long cantidad = laboratorioRepository.findAll()
                .stream()
                .filter(lab -> codigo.equals(lab.getCodigo()))
                .count();

        assertEquals(1L, cantidad);
    }

    @Test
    void registroPublicoCreaResponsableConPasswordCifrada()
            throws Exception {

        String username = "registro_" + codigoUnico();

        mvc.perform(
                        post(REGISTRO)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "nombre": "Responsable API",
                                            "username": "%s",
                                            "email": "%s@example.com",
                                            "password": "%s"
                                        }
                                        """.formatted(
                                                username,
                                                username,
                                                PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.rol").value("RESPONSABLE"))
                .andExpect(jsonPath("$.activo").value(true))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        Usuario usuario = usuarioRepository
                .findByUsername(username)
                .orElseThrow();

        assertEquals("RESPONSABLE", usuario.getRol());
        assertTrue(Boolean.TRUE.equals(usuario.getActivo()));

        assertNotEquals(PASSWORD, usuario.getPasswordHash());

        assertTrue(
                passwordEncoder.matches(
                        PASSWORD,
                        usuario.getPasswordHash()));

        // La cuenta registrada puede iniciar sesión inmediatamente.
        String token = iniciarSesion(usuario);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void registroInvalidoDevuelve400ConDetalles()
            throws Exception {

        mvc.perform(
                        post(REGISTRO)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "nombre": "A",
                                            "username": "x",
                                            "email": "correo-invalido",
                                            "password": "123"
                                        }
                                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nombre").exists())
                .andExpect(jsonPath("$.campos.username").exists())
                .andExpect(jsonPath("$.campos.email").exists())
                .andExpect(jsonPath("$.campos.password").exists());
    }

    @Test
    void registroConUsernameDuplicadoDevuelve409()
            throws Exception {

        Usuario existente = crearUsuario("RESPONSABLE");

        String otroCorreo = "otro_" + codigoUnico() + "@example.com";

        mvc.perform(
                        post(REGISTRO)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "nombre": "Otro responsable",
                                            "username": "%s",
                                            "email": "%s",
                                            "password": "%s"
                                        }
                                        """.formatted(
                                                existente.getUsername(),
                                                otroCorreo,
                                                PASSWORD)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje")
                        .value("El nombre de usuario ya está registrado"));

        assertFalse(usuarioRepository.existsByEmail(otroCorreo));
    }

    @Test
    void paginacionProtegidaYParametrosInvalidos() throws Exception {
        mvc.perform(get("/api/equipos/pagina")).andExpect(status().isUnauthorized());
        String token = iniciarSesion(crearUsuario("RESPONSABLE"));
        mvc.perform(get("/api/equipos/pagina").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .param("page", "0").param("size", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.size").value(5));
        mvc.perform(get("/api/equipos/pagina").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/equipos/lote").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"equipos\":[]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void documentacionOpenApiDisponibleYConJwt() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/equipos/pagina']").exists())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }
}