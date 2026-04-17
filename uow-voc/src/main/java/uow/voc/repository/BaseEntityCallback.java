package uow.voc.repository;

import org.springframework.data.relational.core.conversion.MutableAggregateChange;
import org.springframework.data.relational.core.mapping.event.BeforeSaveCallback;
import org.springframework.stereotype.Component;
import uow.voc.domain.BaseEntity;

import java.time.LocalDateTime;

@Component
public class BaseEntityCallback implements BeforeSaveCallback<BaseEntity> {

    @Override
    public BaseEntity onBeforeSave(BaseEntity aggregate, MutableAggregateChange<BaseEntity> aggregateChange) {
        LocalDateTime now = LocalDateTime.now();

        if (aggregate.getCreateTime() == null) { // create
            aggregate.setCreateTime(now);
        }

        aggregate.setUpdateTime(now);

        return aggregate;
    }
}
