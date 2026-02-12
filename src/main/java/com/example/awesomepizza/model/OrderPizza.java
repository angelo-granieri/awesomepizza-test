package com.example.awesomepizza.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "order_pizzas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPizza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String name;

    @Column(nullable = false)
    private String dough;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    @JsonBackReference
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Order order;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "order_pizza_ingredients",
        joinColumns = @JoinColumn(name = "order_pizza_id")
    )
    @Column(name = "ingredient")
    @Builder.Default
    private List<String> ingredients = new ArrayList<>();
}
