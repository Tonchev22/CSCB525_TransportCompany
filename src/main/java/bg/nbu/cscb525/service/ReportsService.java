package bg.nbu.cscb525.service;

import bg.nbu.cscb525.dao.ReportsDao;

import java.util.Map;

public class ReportsService {
    private final ReportsDao dao = new ReportsDao();

    public int countTransports() { return dao.countTransports(); }
    public double sumTransportPrices() { return dao.sumTransportPrices(); }
    public Map<String, Integer> transportsPerDriver() { return dao.transportsPerDriver(); }
    public double revenueBetween(String fromIncl, String toIncl) { return dao.revenueBetween(fromIncl, toIncl); }
    public Map<String, Double> revenuePerDriver() { return dao.revenuePerDriver(); }
}
