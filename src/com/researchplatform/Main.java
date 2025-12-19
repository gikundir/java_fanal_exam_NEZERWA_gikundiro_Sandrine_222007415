package com.researchplatform;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        ResearcherDAO researcherDAO = new ResearcherDAO();

        // Add a researcher
        Researcher newResearcher = new Researcher();
        newResearcher.setUsername("bob");
        newResearcher.setPasswordHash("changeme");
        newResearcher.setEmail("bob@example.com");
        newResearcher.setFullName("Bob Example");
        newResearcher.setRole("RESEARCHER");
        researcherDAO.addResearcher(newResearcher);

        // List all researchers
        List<Researcher> all = researcherDAO.getAllResearchers();
        for (Researcher r : all) {
            System.out.println(r.getResearcherId() + " | " + r.getUsername() + " | " + r.getFullName());
        }
    }
}
