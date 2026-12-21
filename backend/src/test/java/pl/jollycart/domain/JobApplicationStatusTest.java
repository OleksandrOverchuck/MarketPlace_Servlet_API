package pl.jollycart.domain;
import org.junit.jupiter.api.Test;
import pl.jollycart.job.JobApplicationStatus;
import static org.junit.jupiter.api.Assertions.*;
class JobApplicationStatusTest { @Test void applicationStatesRoundTripByName() { for (var status : JobApplicationStatus.values()) assertEquals(status, JobApplicationStatus.valueOf(status.name())); } }
