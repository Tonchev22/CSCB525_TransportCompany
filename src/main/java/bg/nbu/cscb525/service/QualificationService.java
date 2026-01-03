package bg.nbu.cscb525.service;

import bg.nbu.cscb525.dao.QualificationDao;
import bg.nbu.cscb525.model.Qualification;

import java.util.ArrayList;
import java.util.List;

public class QualificationService {
    private final QualificationDao dao = new QualificationDao();

    public List<Qualification> getAll() {
        return dao.findAll();
    }

    public int ensureQualification(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) {
            throw new IllegalArgumentException("Qualification name is required.");
        }
        String name = rawName.trim();
        Integer existingId = dao.findIdByName(name);
        if (existingId != null) return existingId;
        return dao.insert(name);
    }

    public List<Integer> ensureQualificationsFromCommaSeparated(String text) {
        if (text == null || text.trim().isEmpty()) return List.of();
        String[] parts = text.split(",");
        List<Integer> ids = new ArrayList<>();
        for (String p : parts) {
            String n = p.trim();
            if (!n.isEmpty()) ids.add(ensureQualification(n));
        }
        return ids;
    }
}
