package kz.retker.api.config;

import kz.retker.api.models.*;
import kz.retker.api.repository.ApplicantRepository;
import kz.retker.api.repository.SubsidyApplicationRepository;
import kz.retker.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ApplicantRepository applicantRepository;
    private final SubsidyApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;

    private final Random random = new Random(42);

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded, skipping");
            return;
        }

        seedUsers();
        seedApplicants();
        log.info("Database seeded successfully");
    }

    private void seedUsers() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin"));
        admin.setFullName("System Administrator");
        admin.setRole(Role.ADMIN);

        User analyst = new User();
        analyst.setUsername("analyst");
        analyst.setPassword(passwordEncoder.encode("analyst123"));
        analyst.setFullName("Aigerim Kenzheeva");
        analyst.setRole(Role.ANALYST);

        User committee = new User();
        committee.setUsername("committee");
        committee.setPassword(passwordEncoder.encode("committee123"));
        committee.setFullName("Bolat Saginov");
        committee.setRole(Role.COMMITTEE_MEMBER);

        userRepository.saveAll(List.of(admin, analyst, committee));
        log.info("Seeded 3 users");
    }

    private void seedApplicants() {
        String[] regions = {"Almaty", "Astana", "Turkistan", "Kyzylorda", "Aktobe",
                "Kostanay", "North Kazakhstan", "Akmola", "Pavlodar", "East Kazakhstan"};
        String[] cropNames = {"Golden Harvest", "Steppe Grain", "Green Valley", "Sunny Fields",
                "Agrotek", "KazAgro Plus", "Zhuldyz Farm", "Berkut Agro", "Nurly Zher", "Altyn Dan"};
        String[] livestockNames = {"Nomad Ranch", "Kazakh Livestock", "Turan Meat", "Arka Ranch",
                "Dala Pastoral", "Baiterek Farm", "Saryarka Cattle", "Altai Herd"};
        String[] programs = {"Crop Development 2026", "Livestock Support 2026", "Farm Modernization 2026"};

        int id = 1;

        for (int i = 0; i < cropNames.length; i++) {
            Applicant a = new Applicant();
            a.setBusinessName(cropNames[i]);
            a.setIin(String.format("%012d", 100000000000L + id));
            a.setRegion(regions[i % regions.length]);
            a.setDistrict("District " + (i + 1));
            a.setFarmType(FarmType.CROP);
            a.setLandAreaHectares(50 + random.nextDouble() * 450);
            a.setYearsInOperation(2 + random.nextInt(20));
            a.setEmployeeCount(5 + random.nextInt(50));
            a.setAnnualRevenue(5_000_000 + random.nextDouble() * 95_000_000);
            a.setCropYieldTonnes(a.getLandAreaHectares() * (1.5 + random.nextDouble() * 4));
            a.setHasIrrigation(random.nextBoolean());
            a.setModernEquipmentCount(random.nextInt(8));
            a.setPreviousSubsidyCount(random.nextInt(5));
            a.setPreviousSubsidyTotalAmount(a.getPreviousSubsidyCount() * (1_000_000 + random.nextDouble() * 4_000_000));
            a.setPreviousSubsidyRepaymentRate(0.6 + random.nextDouble() * 0.4);
            a.setOutstandingDebtAmount(random.nextDouble() * a.getAnnualRevenue() * 0.3);
            a.setComplianceViolationCount(random.nextInt(3));
            a.setOrganicCertified(random.nextDouble() > 0.7);
            a.setExportCapable(random.nextDouble() > 0.6);
            a.setContactEmail(cropNames[i].toLowerCase().replace(" ", "") + "@mail.kz");
            a.setContactPhone("+7701" + String.format("%07d", random.nextInt(10000000)));

            applicantRepository.save(a);

            SubsidyApplication app = new SubsidyApplication();
            app.setApplicant(a);
            app.setProgramName(programs[0]);
            app.setRequestedAmount(2_000_000 + random.nextDouble() * 18_000_000);
            app.setPurpose("Expand crop production and improve yield quality");
            app.setPlannedUsage("Purchase of seeds, fertilizers, and crop protection products");
            applicationRepository.save(app);

            id++;
        }

        for (int i = 0; i < livestockNames.length; i++) {
            Applicant a = new Applicant();
            a.setBusinessName(livestockNames[i]);
            a.setIin(String.format("%012d", 100000000000L + id));
            a.setRegion(regions[(i + 3) % regions.length]);
            a.setDistrict("District " + (i + 11));
            a.setFarmType(FarmType.LIVESTOCK);
            a.setLandAreaHectares(100 + random.nextDouble() * 900);
            a.setYearsInOperation(3 + random.nextInt(15));
            a.setEmployeeCount(3 + random.nextInt(30));
            a.setAnnualRevenue(3_000_000 + random.nextDouble() * 47_000_000);
            a.setLivestockCount(20 + random.nextInt(500));
            a.setHasIrrigation(random.nextDouble() > 0.6);
            a.setModernEquipmentCount(random.nextInt(5));
            a.setPreviousSubsidyCount(random.nextInt(4));
            a.setPreviousSubsidyTotalAmount(a.getPreviousSubsidyCount() * (800_000 + random.nextDouble() * 3_000_000));
            a.setPreviousSubsidyRepaymentRate(0.5 + random.nextDouble() * 0.5);
            a.setOutstandingDebtAmount(random.nextDouble() * a.getAnnualRevenue() * 0.4);
            a.setComplianceViolationCount(random.nextInt(4));
            a.setOrganicCertified(random.nextDouble() > 0.8);
            a.setExportCapable(random.nextDouble() > 0.7);
            a.setContactEmail(livestockNames[i].toLowerCase().replace(" ", "") + "@mail.kz");
            a.setContactPhone("+7702" + String.format("%07d", random.nextInt(10000000)));

            applicantRepository.save(a);

            SubsidyApplication app = new SubsidyApplication();
            app.setApplicant(a);
            app.setProgramName(programs[1]);
            app.setRequestedAmount(1_500_000 + random.nextDouble() * 13_500_000);
            app.setPurpose("Livestock breeding improvement and veterinary care");
            app.setPlannedUsage("Feed procurement, veterinary services, and breeding stock");
            applicationRepository.save(app);

            id++;
        }

        log.info("Seeded {} applicants with applications", id - 1);
    }
}
