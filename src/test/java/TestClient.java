import com.dnyan.t24.OFSApiClient;
import com.dnyan.t24.config.Injectable;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;


@Slf4j
public class TestClient extends Injectable {

    @Inject
    private OFSApiClient ofsApiClient;
    @Test
    public void testCallExternalApi() {
        String requestInput = "DATES,INPUT/S/PROCESS//0,INPUTT/123456/CH0010001,CH0010001"; // Example input
        String response = ofsApiClient.send(requestInput);
        System.out.println("Response: "+ response);
        Assert.assertNotNull("Response should not be null", response);
    }
}
