package com.shopsphere.shopsphere.wishlist;

import com.shopsphere.shopsphere.model.Product;
import com.shopsphere.shopsphere.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="wishlist",uniqueConstraints = {
        @UniqueConstraint(
                columnNames = {"user_id","product_id"}
        )
})
public class Wishlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id",nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="product_id",nullable=false)
    private Product product;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Wishlist(){

    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
