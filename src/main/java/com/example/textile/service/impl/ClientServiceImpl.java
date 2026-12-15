package com.example.textile.service.impl;

import com.example.textile.dto.request.CreateClientRequest;
import com.example.textile.dto.request.UpdateClientRequest;
import com.example.textile.dto.response.ClientResponse;
import com.example.textile.entity.Client;
import com.example.textile.exception.ConflictException;
import com.example.textile.exception.ResourceNotFoundException;
import com.example.textile.mapper.ClientMapper;
import com.example.textile.repository.ClientRepository;
import com.example.textile.repository.OrderRepository;
import com.example.textile.service.ClientService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated // valide les parametres annotes @Valid dans l'interface
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;
    private final ClientMapper clientMapper;

    public ClientServiceImpl(ClientRepository clientRepository, OrderRepository orderRepository,
                              ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.orderRepository = orderRepository;
        this.clientMapper = clientMapper;
    }

    @Override
    @Transactional
    public ClientResponse createClient(CreateClientRequest request) {
        if (clientRepository.existsByEmail(request.email())) {
            throw new ConflictException("Un client existe deja avec cet email : " + request.email());
        }
        Client saved = clientRepository.save(clientMapper.toEntity(request));
        return clientMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ClientResponse updateClient(Long id, UpdateClientRequest request) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Client", id));

        if (!client.getEmail().equals(request.email()) && clientRepository.existsByEmail(request.email())) {
            throw new ConflictException("Un client existe deja avec cet email : " + request.email());
        }

        clientMapper.updateEntity(client, request);
        return clientMapper.toResponse(client);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse getClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Client", id));
        return clientMapper.toResponse(client);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClientResponse> listClients(Pageable pageable) {
        return clientRepository.findAll(pageable).map(clientMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClientResponse> listClients(String search, Pageable pageable) {
        if (search == null || search.isBlank()) {
            return listClients(pageable);
        }
        return clientRepository.search(search.trim(), pageable).map(clientMapper::toResponse);
    }

    @Override
    @Transactional
    public void deleteClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Client", id));
        if (orderRepository.existsByClientId(id)) {
            throw new ConflictException(
                    "Impossible de supprimer le client " + client.getNom() + " : il a des commandes");
        }
        clientRepository.delete(client);
    }
}