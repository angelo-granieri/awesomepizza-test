package com.example.awesomepizza.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pizzas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pizza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String name;

    @Column(nullable = false)
    @NotBlank
    private String dough;



    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "pizza_ingredients",
        joinColumns = @JoinColumn(name = "pizza_id")
    )
    @Column(name = "ingredient")
    @Builder.Default
    private List<String> ingredients = new ArrayList<>();
}
