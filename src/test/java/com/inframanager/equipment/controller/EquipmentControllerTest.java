package com.inframanager.equipment.controller;

import com.inframanager.equipment.domain.Equipment;
import com.inframanager.equipment.service.EquipmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EquipmentController.class)
public class EquipmentControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EquipmentService equipmentService;

    @Test
    void shouldGetEquipmentById() throws Exception {
        Equipment equipment = new Equipment(
                "Switch principal",
                "Cisco",
                "Catalyst 9200",
                null
        );

        when(equipmentService.getEquipmentById(1L))
                .thenReturn(equipment);

        mockMvc.perform(get("/equipment/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Switch principal"))
                .andExpect(jsonPath("$.manufacturer").value("Cisco"))
                .andExpect(jsonPath("$.model").value("Catalyst 9200"));
    }

    @Test
    void shouldGetAllEquipment() throws Exception {
        Equipment equipment1 = new Equipment(
                "Switch principal",
                "Cisco",
                "Catalyst 9200",
                null
        );

        Equipment equipment2 = new Equipment(
                "Routeur secondaire",
                "HP",
                "Aruba 6100",
                null
        );

        List<Equipment> equipmentList = List.of(equipment1, equipment2);
        Pageable pageable = PageRequest.of(0, 10);

        Page<Equipment> equipmentPage = new PageImpl<>(
                equipmentList,
                pageable,
                equipmentList.size()
        );

        when(equipmentService.getAllEquipment(null, pageable))
                .thenReturn(equipmentPage);

        mockMvc.perform(
                        get("/equipment")
                                .param("page", "0")
                                .param("size", "10")
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Switch principal"))
                .andExpect(jsonPath("$.content[0].manufacturer").value("Cisco"))
                .andExpect(jsonPath("$.content[1].name").value("Routeur secondaire"))
                .andExpect(jsonPath("$.content[1].manufacturer").value("HP"));
    }


    @Test
    void shouldSearchEquipment() throws Exception {
        Equipment equipment1 = new Equipment(
                "Switch principal",
                "Cisco",
                "Catalyst 9200",
                null
        );

        Equipment equipment2 = new Equipment(
                "Routeur secondaire",
                "HP",
                "Aruba 6100",
                null
        );

        Equipment equipment3 = new Equipment(
                "Switch secondaire",
                "Cisco",
                "Catalyst 9200",
                null
        );

        List<Equipment> equipmentList = List.of(equipment1, equipment3);
        Pageable pageable = PageRequest.of(0, 10);
        String search = "Cisco";

        Page<Equipment> equipmentPage = new PageImpl<>(
                equipmentList,
                pageable,
                equipmentList.size()
        );

        when(equipmentService.getAllEquipment(search, pageable))
                .thenReturn(equipmentPage);

        mockMvc.perform(
                        get("/equipment")
                                .param("search", "Cisco")
                                .param("page", "0")
                                .param("size", "10")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Switch principal"))
                .andExpect(jsonPath("$.content[1].name").value("Switch secondaire"))
                .andExpect(jsonPath("$.content[0].manufacturer").value("Cisco"))
                .andExpect(jsonPath("$.content[1].manufacturer").value("Cisco"));
    }


    @Test
    void shouldCreateEquipment() throws Exception {

        String requestBody = """
                {
                    "name": "Switch principal",
                    "manufacturer": "Cisco",
                    "model": "Catalyst 9200"
                }
                """;
        Equipment equipment = new Equipment(
                "Switch principal",
                "Cisco",
                "Catalyst 9200",
                null
        );
        when(equipmentService.createEquipment(
                "Switch principal",
                "Cisco",
                "Catalyst 9200"
        )).thenReturn(equipment);
        mockMvc.perform(
                        post("/equipment")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Switch principal"))
                .andExpect(jsonPath("$.manufacturer").value("Cisco"))
                .andExpect(jsonPath("$.model").value("Catalyst 9200"));
    }

    @Test
    void shouldRejectEquipmentWithBlankName() throws Exception {
        String requestBody = """
                {
                    "name": "",
                    "manufacturer": "Cisco",
                    "model": "Catalyst 9200"
                }
                """;

        mockMvc.perform(
                        post("/equipment")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest());
        verifyNoInteractions(equipmentService);
    }


    @Test
    void shouldUpdateEquipment() throws Exception {

        String requestBody = """
                {
                    "name": "Switch principal modifié",
                    "manufacturer": "Cisco",
                    "model": "Catalyst 9300"
                }
                """;

        Equipment equipment = Equipment.reconstitute(
                1L,
                "Switch principal modifié",
                "Cisco",
                "Catalyst 9300",
                null
        );

        when(equipmentService.updateEquipment(
                1L,
                "Switch principal modifié",
                "Cisco",
                "Catalyst 9300"
        )).thenReturn(equipment);


        mockMvc.perform(
                        put("/equipment/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Switch principal modifié"))
                .andExpect(jsonPath("$.manufacturer").value("Cisco"))
                .andExpect(jsonPath("$.model").value("Catalyst 9300"));
    }


    @Test
    void shouldDeleteEquipment() throws Exception {

        mockMvc.perform(
                        delete("/equipment/1")
                )
                .andExpect(status().isNoContent());

        verify(equipmentService).deleteEquipment(1L);
    }


}
