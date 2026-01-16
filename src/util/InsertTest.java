package util;

import model.Citizen;
import service.NadraManager;

/**
 * Quick sanity test: attempts to insert a citizen and prints success/failure.
 */
public class InsertTest {
    public static void main(String[] args) {
        try {
            if (!DBUtil.testConnection()) {
                System.out.println("DB connection failed; cannot test insert.");
                return;
            }

            DBUtil.ensureCitizenSchema();

            NadraManager manager = new NadraManager();
            Citizen c = new Citizen(
                "Test User",
                "Test Father",
                "Male",
                "1999-01-01",
                "Test Address",
                "Pakistan"
            );

            boolean ok = manager.addCitizen(c);
            System.out.println(ok ? "INSERT OK, CNIC=" + c.getCnic() : "INSERT FAILED: " + manager.getLastErrorMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


