package com.doj0.e_commerce_api.user.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.doj0.e_commerce_api.address.entity.Address;
import com.doj0.e_commerce_api.cart.entity.Cart;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.user.enums.Role;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "first_name", nullable = false, length = 150)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 150)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private Role role = Role.CUSTOMER;

    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;



    // Relations 

    @OneToOne(
        mappedBy = "user", 
        fetch = FetchType.LAZY, 
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private Cart cart; 

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Address> addresses = new ArrayList<>();

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();


    public void addAddress(Address address) {
        if (addresses.contains(address)) return; 
        
        addresses.add(address);
        address.setUser(this);
    }

    public void addOrder(Order order) {
        if (orders.contains(order)) return; 

        orders.add(order);
        order.setUser(this);
    }

    public void removeAddress(Address address) {
        addresses.remove(address);
    }

    public void removeOrder(Order order) {
        orders.remove(order);
    }
}
