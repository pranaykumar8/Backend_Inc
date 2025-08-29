package com.gadgets.Gadgets.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.gadgets.Gadgets.entity.Gadget;
import com.gadgets.Gadgets.securityy.JwtUtil;
import com.gadgets.Gadgets.service.GadgetService;

//@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/gadgets")
public class GadgetController {

	private final GadgetService gadgetService;
	
	private final JwtUtil jwtUtil;

	
	public GadgetController(GadgetService gadgetService, JwtUtil jwtUtil) {
	    this.gadgetService = gadgetService;
	    this.jwtUtil = jwtUtil;   // ✅ Use Spring-injected bean
	}


	@PostMapping
	public ResponseEntity<?> addGadget(
	        @RequestBody Gadget gadget,
	        @RequestHeader("Authorization") String token) {

	    String jwt = token.substring(7);
	    String email = jwtUtil.extractEmail(jwt);
	    String role = jwtUtil.extractRole(jwt);

	    if (!"USER".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
	        return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                             .body("You are not allowed to add gadgets.");
	    }

	    gadget.setAddedBy(email);
	    
	    Gadget savedGadget = gadgetService.addGadget(gadget);
	    return ResponseEntity.ok(savedGadget);
	}

	    
    // READ ALL
    @GetMapping
    public ResponseEntity<List<Gadget>> getAllGadgets() {
        return ResponseEntity.ok(gadgetService.getAllGadgets());
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<Gadget> getGadgetById(@PathVariable Long id) {
        return gadgetService.getGadgetById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
 // GadgetController.java
    @GetMapping("/page")
    public ResponseEntity<Page<Gadget>> getAllGadgetsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Page<Gadget> gadgets = gadgetService.getAllGadgetsPaginated(page, size);
        return ResponseEntity.ok(gadgets);
    }


    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Gadget> updateGadget(@PathVariable Long id, @RequestBody Gadget gadgetDetails) {
        return ResponseEntity.ok(gadgetService.updateGadget(id, gadgetDetails));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGadget(@PathVariable Long id) {
        gadgetService.deleteGadget(id);
        return ResponseEntity.noContent().build();
    }
    
    
    // Get gadgets for logged-in user
    @GetMapping("/my-gadgets")
    public ResponseEntity<?> getUserGadgets(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7);
        String email = jwtUtil.extractEmail(jwt); // email from JWT
        String role = jwtUtil.extractRole(jwt);

        if (!"USER".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only users with role USER can access their gadgets.");
        }

        List<Gadget> gadgets = gadgetService.getGadgetsByUserEmail(email);
        return ResponseEntity.ok(gadgets);
    }



}
