package com.example.textile.service;

import com.example.textile.dto.request.CreateClientRequest;
import com.example.textile.dto.request.UpdateClientRequest;
import com.example.textile.dto.response.ClientResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClientService {

    ClientResponse createClient(@Valid CreateClientRequest request);

    ClientResponse updateClient(Long id, @Valid UpdateClientRequest request);

    ClientResponse getClient(Long id);

    Page<ClientResponse> listClients(Pageable pageable);

    // search null ou vide : equivalent a listClients(pageable)
    Page<ClientResponse> listClients(String search, Pageable pageable);

    // Refuse (ConflictException) si le client a des commandes
    void deleteClient(Long id);
}