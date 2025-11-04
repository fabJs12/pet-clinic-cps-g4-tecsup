package com.tecsup.petclinic.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.sql.Date;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.tecsup.petclinic.entities.Visit;
import com.tecsup.petclinic.exceptions.VisitNotFoundException;

import lombok.extern.slf4j.Slf4j;

@SpringBootTest
@Slf4j
public class VisitServiceTest {

    @Autowired
    private VisitService visitService;

    @Test
    public void testFindVisitById() {
        Integer ID = 1;
        String DESC_EXPECTED = "rabies shot";
        Visit visit = null;

        try {
            visit = this.visitService.findById(ID);
        } catch (VisitNotFoundException e) {
            fail(e.getMessage());
        }

        assertNotNull(visit);
        assertEquals(ID, visit.getId());
        assertEquals(DESC_EXPECTED, visit.getDescription());
        log.info("Visit found: " + visit);
    }

    @Test
    public void testFindByPetId() {
        int PET_ID = 7;
        int SIZE_EXPECTED = 2;

        List<Visit> visits = this.visitService.findByPetId(PET_ID);

        assertEquals(SIZE_EXPECTED, visits.size());
        log.info("Visits found for pet_id " + PET_ID + ": " + visits.size());
    }

    @Test
    public void testCreateVisit() {
        int PET_ID = 1;
        Date VISIT_DATE = Date.valueOf("2025-10-20");
        String DESCRIPTION = "Checkup general";

        Visit visit = new Visit(PET_ID, VISIT_DATE, DESCRIPTION);
        Visit visitCreated = this.visitService.create(visit);

        log.info("VISIT CREATED: " + visitCreated.toString());

        assertNotNull(visitCreated.getId());
        assertEquals(PET_ID, visitCreated.getPetId());
        assertEquals(VISIT_DATE, visitCreated.getVisitDate());
        assertEquals(DESCRIPTION, visitCreated.getDescription());
    }

    @Test
    public void testUpdateVisit() {

        int PET_ID = 2; // 'Basil'
        Date VISIT_DATE = Date.valueOf("2025-11-01");
        String DESCRIPTION = "Vacuna inicial";

        Visit visit = new Visit(PET_ID, VISIT_DATE, DESCRIPTION);

        Visit visitCreated = this.visitService.create(visit);
        log.info("Visit created: " + visitCreated);

        String UP_DESCRIPTION = "Vacuna de refuerzo";
        Date UP_VISIT_DATE = Date.valueOf("2025-11-30");

        visitCreated.setDescription(UP_DESCRIPTION);
        visitCreated.setVisitDate(UP_VISIT_DATE);

        Visit visitUpdated = this.visitService.update(visitCreated);
        log.info("Visit updated: " + visitUpdated);

        assertEquals(visitCreated.getId(), visitUpdated.getId());
        assertEquals(PET_ID, visitUpdated.getPetId());
        assertEquals(UP_DESCRIPTION, visitUpdated.getDescription());
        assertEquals(UP_VISIT_DATE, visitUpdated.getVisitDate());
    }

    @Test
    public void testDeleteVisit() {
        int PET_ID = 3;
        Date VISIT_DATE = Date.valueOf("2025-12-01");
        String DESCRIPTION = "Visita para eliminar";

        Visit visit = new Visit(PET_ID, VISIT_DATE, DESCRIPTION);

        visit = this.visitService.create(visit);
        log.info("Visit to be deleted: " + visit);

        try {
            this.visitService.delete(visit.getId());
        } catch (VisitNotFoundException e) {
            fail(e.getMessage());
        }

        try {
            this.visitService.findById(visit.getId());
            assertTrue(false, "La visita no fue eliminada, aún se encontró por ID.");
        } catch (VisitNotFoundException e) {
            assertTrue(true);
            log.info("Visit deleted successfully.");
        }
    }
}
