import { Button, Card, Form, Input, message, Select, Typography } from '@convertlab/c-design';
import { service, urls } from '@convertlab/ui-common';
import React, { useEffect, useState } from 'react';
// import { DndProvider, DragSource, DropTarget } from 'react-dnd';
// import { HTML5Backend } from 'react-dnd-html5-backend';
import './EditPriorityCollection.less';
import { useListIdNameMap } from './PrioritySetting';

const ListService = service.meta.list;
const { Text } = Typography;

const { TextArea } = Input;

const ListItem = ({ listId, name, priority }) => (
  <Card
    className="cl-section-card priority-item"
    title={
      <>
        <Text style={{ marginRight: 5 }}>{priority < 10 ? `0${priority}` : priority}</Text>
        <a href={`${urls.customer_group}#/view/${listId}`} target="_blank">
          {name}
        </a>
      </>
    }
  ></Card>
);

// const DropDivider = DropTarget(
//   'list',
//   {
//     drop(props, monitor) {
//       const dragIndex = monitor.getItem().priority;
//       const hoverIndex = props.priority;
//       monitor.getItem().priority = hoverIndex;
//       props.onMove(dragIndex, hoverIndex);
//     },
//   },
//   (connect, monitor) => ({
//     connectDropTarget: connect.dropTarget(),
//     isOver: monitor.isOver(),
//   })
// )(function ({ isOver, connectDropTarget }) {
//   return connectDropTarget(
//     <span className={`priority-item-placeholder ${isOver ? 'hover' : ''}`}></span>
//   );
// });

// const DragListItem = DragSource(
//   'list',
//   {
//     beginDrag(props) {
//       return {
//         priority: props.priority,
//         listId: props.listId,
//       };
//     },
//   },
//   (connect) => ({
//     connectDragSource: connect.dragSource(),
//   })
// )(function ({ isDragging, listId, name, priority, connectDragSource }) {
//   const opacity = isDragging ? 0.2 : 1;
//   return connectDragSource(
//     <span style={{ opacity, display: 'inline-block' }}>
//       <ListItem {...{ listId, name, priority }} />
//     </span>
//   );
// });

export default function EditPriorityCollection({ priorityGroup = {}, onSave, onCancel }) {
  const [name, setName] = useState(priorityGroup.name);
  const [description, setDescription] = useState(priorityGroup.description);
  const [groups, setGroups] = useState([]);

  const [idList, setIdList] = useState(priorityGroup?.contents?.map((c) => c.listId) || []);
  const { loading, listIdNameMap, setLoading } = useListIdNameMap({ idList });

  async function getGroups(query) {
    setLoading(true);
    const { rows } = await ListService.query(query, 1, 100);
    for (const group of rows) {
      if (!groups.find((g) => g.id === group.id)) {
        groups.unshift(group);
      }
    }
    setGroups(groups);
    setLoading(false);
  }

  useEffect(() => {
    getGroups();
  }, []);

  const { id } = priorityGroup;
  async function onConfirm() {
    if (!name) {
      message.error('群组集名称不能为空');
      return;
    } else if (!idList || idList.length === 0) {
      message.error('请选择群组');
      return;
    } else if (idList.length > 50) {
      message.error('群组不能超过50个');
      return;
    }

    let result;
    const data = {
      name,
      description,
      contents: idList.map((listId, priority) => ({ listId, priority })),
    };

    if (id) {
      result = await ListService.priority.update(id, data);
    } else {
      result = await ListService.priority.create(data);
    }
    if (result.error) {
      let errorMessage = `${id ? '更新' : '新建'}群组集失败, `;
      if (result.error.code == '400003') {
        errorMessage += '群组集名称已存在';
      } else {
        errorMessage += result.error.message;
      }
      message.error(errorMessage);
    } else {
      message.success(`${id ? '更新' : '新建'}群组集成功`);
      onSave();
    }
  }

  function onMove(dragIndex, hoverIndex) {
    const [listId] = idList.splice(dragIndex, 1);
    idList.splice(dragIndex > hoverIndex ? hoverIndex + 1 : hoverIndex, 0, listId);
    setIdList([...idList]);
  }

  if (!loading) {
    for (const id of idList) {
      if (!groups.find((g) => g.id === id)) {
        groups.unshift({ id });
      }
    }
  }

  return (
    <Card
      title={`${id ? '编辑' : '新建'}群组集`}
      style={{ width: 960, margin: 'auto' }}
      actions={[
        <Button onClick={onCancel}>取消</Button>,
        <Button primary onClick={onConfirm}>
          确定
        </Button>,
      ]}
    >
      <Form labelCol={{ span: 6 }} wrapperCol={{ span: 18 }}>
        <Form.Item required label="群组集名称">
          <Input value={name} onChange={(e) => setName(e.target.value)} />
        </Form.Item>
        <Form.Item label="群组描述">
          <TextArea
            autoSize={{ maxRows: 6, minRows: 3 }}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            maxLength={300}
          />
        </Form.Item>
        <Form.Item required label="优先级设置" className=" cl-form-item-first-line-input">
          <Select
            mode="multiple"
            value={idList}
            onChange={setIdList}
            loading={loading}
            onSearch={(q) => getGroups({ q })}
            className="-line"
            optionFilterProp="children"
          >
            {groups.map(({ name, id }) => (
              <Select.Option value={id} title={name || listIdNameMap[id]} key={id}>
                {name || listIdNameMap[id]}
              </Select.Option>
            ))}
          </Select>
          {/* <DndProvider backend={HTML5Backend}>
            {idList?.map((listId, priority) => {
              return (
                <>
                  <DragListItem listId={listId} name={listIdNameMap[listId]} priority={priority} />
                  <DropDivider priority={priority} onMove={onMove} />
                </>
              );
            })}
          </DndProvider> */}
        </Form.Item>
      </Form>
    </Card>
  );
}
