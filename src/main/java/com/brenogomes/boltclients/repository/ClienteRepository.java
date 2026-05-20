package com.brenogomes.boltclients.repository;

import com.brenogomes.boltclients.model.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Query("SELECT c FROM Cliente c WHERE c.ativo = true ORDER BY c.createdAt DESC LIMIT 20")
    List<Cliente> findLast20Clients();

    Optional<Cliente> findByDocumento(String documento);

    List<Cliente> findByAtivoTrue();

    Optional<Cliente> findByClientIdAndAtivoTrue( Long clientId);
}
