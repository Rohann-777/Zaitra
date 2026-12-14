package com.example.textile.controller.web;

import com.example.textile.dto.request.CreateClientRequest;
import com.example.textile.dto.response.ClientResponse;
import com.example.textile.exception.ConflictException;
import com.example.textile.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clients")
public class ClientWebController {

    private final ClientService clientService;

    public ClientWebController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public String list(Pageable pageable, Model model) {
        Page<ClientResponse> clients = clientService.listClients(pageable);
        model.addAttribute("clients", clients);
        return "clients/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("formData", new ClientFormData());
        return "clients/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("formData") ClientFormData formData, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "clients/form";
        }

        try {
            CreateClientRequest request = new CreateClientRequest(
                    formData.getNom(), formData.getEmail(), formData.getTelephone(), formData.getAdresse());
            clientService.createClient(request);
        } catch (ConflictException ex) {
            bindingResult.rejectValue("email", "conflict", ex.getMessage());
            return "clients/form";
        }

        return "redirect:/clients";
    }
}