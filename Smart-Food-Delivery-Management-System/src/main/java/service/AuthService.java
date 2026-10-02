package service;
import domain.Customer;
import java.util.HashMap;
import java.util.Map;

public class AuthService {

	private Map<String, Customer> database = new HashMap<>();
	
	public void register(Customer customer) {
        database.put(customer.getEmail(), customer);
    }
	
	public boolean login(String email, String password) {
        if (email == null || password == null) {
            return false;
        }
        
        Customer customer = database.get(email);
        if (customer != null) {
            return customer.getPassword().equals(password);
        }
        
        return false;
    }
}
