package uow.email.adapter.repository;

import org.springframework.data.relational.core.conversion.MutableAggregateChange;
import org.springframework.data.relational.core.mapping.event.BeforeSaveCallback;
import org.springframework.stereotype.Component;
import uow.email.adapter.domain.UeaEntity;

import java.time.LocalDateTime;

@Component
public class EaEntityCallback implements BeforeSaveCallback<UeaEntity> {

    @Override
    public UeaEntity onBeforeSave(UeaEntity aggregate, MutableAggregateChange<UeaEntity> aggregateChange) {
        LocalDateTime now = LocalDateTime.now();

        if (aggregate.getCreateTime() == null) { // create
            aggregate.setCreateTime(now);
        }

        aggregate.setUpdateTime(now);

        return aggregate;
    }
}
