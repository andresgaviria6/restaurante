package co.edu.universidad.restauranteapp.model;

import co.edu.universidad.restauranteapp.util.JsonListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer number;
    private String customer;
    private Long customerId;
    private String service;

    @Convert(converter = JsonListConverter.class)
    @Column(name = "lines_json", columnDefinition = "clob")
    private List<Map<String, Object>> lines = new ArrayList<>();

    @Convert(converter = JsonListConverter.class)
    @Column(name = "payments_json", columnDefinition = "clob")
    private List<Map<String, Object>> payments = new ArrayList<>();

    private Double total;
    private Double paid;
    private Double balance;
    private String accountState;
    private String status;
    private String lastProductAt;
    private String closedAt;
    private String createdAt;
    private String updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }

    public String getCustomer() { return customer; }
    public void setCustomer(String customer) { this.customer = customer; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    public List<Map<String, Object>> getLines() { return lines; }
    public void setLines(List<Map<String, Object>> lines) { this.lines = lines; }

    public List<Map<String, Object>> getPayments() { return payments; }
    public void setPayments(List<Map<String, Object>> payments) { this.payments = payments; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }

    public Double getPaid() { return paid; }
    public void setPaid(Double paid) { this.paid = paid; }

    public Double getBalance() { return balance; }
    public void setBalance(Double balance) { this.balance = balance; }

    public String getAccountState() { return accountState; }
    public void setAccountState(String accountState) { this.accountState = accountState; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLastProductAt() { return lastProductAt; }
    public void setLastProductAt(String lastProductAt) { this.lastProductAt = lastProductAt; }

    public String getClosedAt() { return closedAt; }
    public void setClosedAt(String closedAt) { this.closedAt = closedAt; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
