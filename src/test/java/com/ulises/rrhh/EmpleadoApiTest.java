package com.ulises.rrhh;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.ulises.rrhh.repository.DepartamentoRepository;
import com.ulises.rrhh.repository.EmpleadoRepository;
import com.ulises.rrhh.repository.PuestoRepository;

@SpringBootTest
@AutoConfigureMockMvc
class EmpleadoApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private EmpleadoRepository empleados;
    @Autowired
    private PuestoRepository puestos;
    @Autowired
    private DepartamentoRepository departamentos;

    private long departamentoId;
    private long puestoId;
    private long otroDepartamentoId;
    private long puestoOtroDepartamentoId;

    @BeforeEach
    void prepararDatos() throws Exception {
        empleados.deleteAll();
        puestos.deleteAll();
        departamentos.deleteAll();

        departamentoId = crear("/api/departamentos", "{\"nombre\":\"Sistemas\"}");
        puestoId = crear("/api/puestos",
                "{\"nombre\":\"Dev\",\"nivel\":\"Junior\",\"departamentoId\":" + departamentoId + "}");
        otroDepartamentoId = crear("/api/departamentos", "{\"nombre\":\"Ventas\"}");
        puestoOtroDepartamentoId = crear("/api/puestos",
                "{\"nombre\":\"Vendedor\",\"nivel\":\"Junior\",\"departamentoId\":" + otroDepartamentoId + "}");
    }

    @Test
    void crearEmpleadoValidoResponde201() throws Exception {
        enviarEmpleado(post("/api/empleados"), "40123456", "ana@example.com", puestoId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.puestoNombre").value("Dev"));
    }

    @Test
    void datosInvalidosResponden400ConDetalle() throws Exception {
        mvc.perform(post("/api/empleados").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"\",\"dni\":\"1\",\"email\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles").isNotEmpty());
    }

    @Test
    void empleadoInexistenteResponde404() throws Exception {
        mvc.perform(get("/api/empleados/999999")).andExpect(status().isNotFound());
    }

    @Test
    void dniDuplicadoResponde409() throws Exception {
        enviarEmpleado(post("/api/empleados"), "40123456", "ana@example.com", puestoId)
                .andExpect(status().isCreated());
        enviarEmpleado(post("/api/empleados"), "40123456", "otra@example.com", puestoId)
                .andExpect(status().isConflict());
    }

    @Test
    void puestoDeOtroDepartamentoResponde400() throws Exception {
        enviarEmpleado(post("/api/empleados"), "40123456", "ana@example.com", puestoOtroDepartamentoId)
                .andExpect(status().isBadRequest());
    }

    @Test
    void bajaEsLogicaYBloqueaModificaciones() throws Exception {
        long id = crearEmpleado();

        mvc.perform(delete("/api/empleados/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/empleados/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("INACTIVO"))
                .andExpect(jsonPath("$.fechaEgreso").isNotEmpty());
        mvc.perform(delete("/api/empleados/" + id)).andExpect(status().isBadRequest());
        mvc.perform(put("/api/empleados/" + id).contentType(MediaType.APPLICATION_JSON)
                .content(actualizacion()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarEmpleadoActivoResponde200() throws Exception {
        long id = crearEmpleado();

        mvc.perform(put("/api/empleados/" + id).contentType(MediaType.APPLICATION_JSON)
                .content(actualizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apellido").value("Gomez"));
    }

    private long crearEmpleado() throws Exception {
        String respuesta = enviarEmpleado(post("/api/empleados"), "40123456", "ana@example.com", puestoId)
                .andReturn().getResponse().getContentAsString();
        return extraerId(respuesta);
    }

    private ResultActions enviarEmpleado(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder metodo,
            String dni, String email, long puesto) throws Exception {
        String json = """
                {"nombre":"Ana","apellido":"Perez","dni":"%s","email":"%s","telefono":"1122334455",
                 "fechaNacimiento":"1998-06-15","fechaIngreso":"2024-03-01",
                 "departamentoId":%d,"puestoId":%d}""".formatted(dni, email, departamentoId, puesto);
        return mvc.perform(metodo.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String actualizacion() {
        return """
                {"nombre":"Ana","apellido":"Gomez","email":"ana@example.com","telefono":"1199",
                 "departamentoId":%d,"puestoId":%d}""".formatted(departamentoId, puestoId);
    }

    private long crear(String url, String json) throws Exception {
        String respuesta = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return extraerId(respuesta);
    }

    private long extraerId(String json) {
        return Long.parseLong(json.replaceAll("^\\{\"id\":(\\d+).*$", "$1"));
    }
}
