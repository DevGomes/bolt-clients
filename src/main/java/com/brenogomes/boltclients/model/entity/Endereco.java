package com.brenogomes.boltclients.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "endereco")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Endereco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEndereco;

    @Column(name = "endereco", nullable = false, length = 250)
    private String endereco;

    @Column(name = "numero", nullable = false)
    private Integer numero;

    @Column(name = "cep", nullable = false, length = 10)
    private String cep;

    @Column(name = "complemento", length = 200)
    private String complemento;

    @Column(name = "cidade", length = 100)
    private String cidade;

    @Column(name = "uf", length = 2)
    private String uf;
}
