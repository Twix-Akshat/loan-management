package com.loanmanagement.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;
    @Column(length = 30)
    private String phone;

    // Inverse side: the foreign key lives in loans.client_id
    @OneToMany(mappedBy = "client")
    private List<Loan> loans = new ArrayList<>();

    protected Client() { }   // required by JPA

    public Client(String firstName, String lastName, String email, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
    }

    public void addLoan(Loan loan) {   // keeps both sides consistent
        loans.add(loan);
        loan.setClient(this);
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public List<Loan> getLoans() { return loans; }

    @Override
    public String toString() {   // never print loans (lazy, recursive)
        return "Client[id=" + id + ", email=" + email + "]";
    }
}
