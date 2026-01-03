package bg.nbu.cscb525.service;

import bg.nbu.cscb525.dao.CompanyDao;
import bg.nbu.cscb525.model.Company;

import java.util.List;

public class CompanyService {
    private final CompanyDao dao = new CompanyDao();

    public List<Company> getCompaniesOrderedByName() {
        return dao.findAll("NAME");
    }

    public List<Company> getCompaniesOrderedByRevenue() {
        return dao.findAll("REVENUE");
    }

    public List<Company> getCompaniesDefault() {
        return dao.findAll("DEFAULT");
    }

    public Company create(String name, double revenue) {
        validate(name, revenue);
        Company c = new Company(null, name.trim(), revenue);
        int id = dao.insert(c);
        c.setId(id);
        return c;
    }

    public void update(int id, String name, double revenue) {
        if (id <= 0) throw new IllegalArgumentException("Invalid company id.");
        validate(name, revenue);
        dao.update(new Company(id, name.trim(), revenue));
    }

    public void delete(int id) {
        if (id <= 0) throw new IllegalArgumentException("Invalid company id.");
        dao.deleteById(id);
    }

    private void validate(String name, double revenue) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Company name is required.");
        }
        if (revenue < 0) {
            throw new IllegalArgumentException("Revenue cannot be negative.");
        }
    }
}