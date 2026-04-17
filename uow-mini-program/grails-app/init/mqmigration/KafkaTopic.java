package mqmigration;

import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Created by cc on 2020/5/20.
 */
public class KafkaTopic {

    @NotNull
    private String name;

    @NotNull
    @NotEmpty
    private List<String> consumerServices;

    private boolean broadcast = false;

    @Min(1)
    private int partitions;

    private Short replications;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getConsumerServices() {
        return consumerServices;
    }

    public void setConsumerServices(List<String> consumerServices) {
        this.consumerServices = consumerServices;
    }

    public int getPartitions() {
        return partitions;
    }

    public void setPartitions(int partitions) {
        this.partitions = partitions;
    }

    public Short getReplications() {
        return replications;
    }

    public void setReplications(Short replications) {
        this.replications = replications;
    }

    public boolean isBroadcast() {
        return broadcast;
    }

    public void setBroadcast(boolean broadcast) {
        this.broadcast = broadcast;
    }

}
