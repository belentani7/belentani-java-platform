package com.belentani.platform.web;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CatalogControllerTest {
 private final CatalogController controller=new CatalogController();
 @Test void returnsProducts(){assertEquals(6,controller.catalog("").size());}
 @Test void filtersIgnoringCase(){assertEquals("secure-t",controller.catalog("ciberseguridad").get(0).id());}
 @Test void filtersIgnoringDiacritics(){assertTrue(controller.catalog("MUSICA").stream().anyMatch(p -> p.id().equals("judas-experience")));}
 @Test void noMatches(){assertTrue(controller.catalog("unavailable").isEmpty());}
}