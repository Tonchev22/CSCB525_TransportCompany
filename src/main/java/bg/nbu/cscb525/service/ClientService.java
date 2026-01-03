package bg.nbu.cscb525.service;

import bg.nbu.cscb525.dao.ClientDao;
import bg.nbu.cscb525.model.Client;

import java.util.List;

public class ClientService {
    private final ClientDao dao = new ClientDao();

    public List<Client> getAll() {
        return dao.findAll();
    }

    public Client create(int companyId, String name, String email, String phone, boolean hasPaid) {
        validate(companyId, name);
        Client c = new Client(null, companyId, name.trim(), normalize(email), normalize(phone), hasPaid);
        int id = dao.insert(c);
        c.setId(id);
        return c;
    }

    public void update(int id, int companyId, String name, String email, String phone, boolean hasPaid) {
        if (id <= 0) throw new IllegalArgumentException("Invalid client id.");
        validate(companyId, name);
        dao.update(new Client(id, companyId, name.trim(), normalize(email), normalize(phone), hasPaid));
    }

    public void delete(int id) {
        if (id <= 0) throw new IllegalArgumentException("Invalid client id.");
        dao.deleteById(id);
    }

    private void validate(int companyId, String name) {
        if (companyId <= 0) throw new IllegalArgumentException("Company is required.");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Client name is required.");
    }

    private String normalize(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}