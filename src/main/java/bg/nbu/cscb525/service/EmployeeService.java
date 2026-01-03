package bg.nbu.cscb525.service;

import bg.nbu.cscb525.dao.EmployeeDao;
import bg.nbu.cscb525.dao.EmployeeQualificationDao;
import bg.nbu.cscb525.model.Employee;

import java.util.List;

public class EmployeeService {
    private final EmployeeDao employeeDao = new EmployeeDao();
    private final EmployeeQualificationDao eqDao = new EmployeeQualificationDao();

    public List<Employee> getAll() {
        return employeeDao.findAll();
    }

    public Employee create(int companyId, String fullName, String role, double salary) {
        validate(companyId, fullName, role, salary);
        Employee e = new Employee(null, companyId, fullName.trim(), role.trim(), salary);
        int id = employeeDao.insert(e);
        e.setId(id);
        return e;
    }

    public void update(int id, int companyId, String fullName, String role, double salary) {
        if (id <= 0) throw new IllegalArgumentException("Invalid employee id.");
        validate(companyId, fullName, role, salary);
        employeeDao.update(new Employee(id, companyId, fullName.trim(), role.trim(), salary));
    }

    public void delete(int id) {
        if (id <= 0) throw new IllegalArgumentException("Invalid employee id.");
        employeeDao.deleteById(id);
    }

    public void setQualificationIds(int employeeId, List<Integer> qualificationIds) {
        if (employeeId <= 0) throw new IllegalArgumentException("Invalid employee id.");
        eqDao.setQualifications(employeeId, qualificationIds);
    }

    public List<String> getQualificationNames(int employeeId) {
        if (employeeId <= 0) throw new IllegalArgumentException("Invalid employee id.");
        return eqDao.findQualificationNamesByEmployeeId(employeeId);
    }

    private void validate(int companyId, String fullName, String role, double salary) {
        if (companyId <= 0) throw new IllegalArgumentException("Company is required.");
        if (fullName == null || fullName.trim().isEmpty()) throw new IllegalArgumentException("Full name is required.");
        if (role == null || role.trim().isEmpty()) throw new IllegalArgumentException("Role is required.");
        if (salary < 0) throw new IllegalArgumentException("Salary cannot be negative.");
    }
}
