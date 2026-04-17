import { Table, Popover, Card, Layout, Typography, Spin } from '@convertlab/c-design';
import { useEffect, useState } from 'react';
import { service, urls } from '@convertlab/ui-common';
const ListService = service.meta.list;
const { Text } = Typography;
import EditPriorityCollection from './EditPriorityCollection';

const ListItem = ({ listId, name, priority }) => (
  <Card
    className="cl-section-card priority-item-read-only"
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

function ListItemPopover({ contents }) {
  const [visible, setVisible] = useState(false);
  const [idList, setIdList] = useState([]);
  const { listIdNameMap, loading } = useListIdNameMap({ idList });

  function onVisibleChange(visible) {
    setVisible(visible);
  }

  useEffect(() => {
    if (visible) {
      setIdList(contents.map((c) => c.listId));
    }
  }, [visible]);

  return (
    <Popover
      trigger="click"
      visible={visible}
      onVisibleChange={onVisibleChange}
      content={
        loading ? (
          <Spin />
        ) : (
          contents.map((list) => <ListItem {...list} name={listIdNameMap[list.listId]} />)
        )
      }
    >
      <a>{`${contents.length}个群组`}</a>
    </Popover>
  );
}

export default function PrioritySetting() {
  const [collection, setCollection] = useState();
  const [editor, setEditor] = useState(false);
  const [loading, setLoading] = useState(false);

  async function getCollection(query) {
    setLoading(true);
    try {
      const rows = await ListService.priority.list(query);
      setCollection(
        rows.reverse().map((r) => {
          r.contents.sort((a, b) => a.priority - b.priority);
          return r;
        })
      );
    } catch (e) {
      console.log('get priority group collection failed', e);
      setCollection([]);
    }
    setLoading(false);
  }

  useEffect(() => {
    getCollection();
  }, []);

  return (
    <Layout>
      <Layout.Content>
        {editor ? (
          <EditPriorityCollection
            priorityGroup={editor}
            onSave={() => {
              getCollection();
              setEditor();
            }}
            onCancel={() => setEditor()}
          />
        ) : (
          <Table
            loading={loading}
            tableActions={[
              {
                text: '新建',
                onClick: () => setEditor({}),
                icon: 'plus-circle',
              },
            ]}
            dataSource={collection}
            columns={[
              { dataIndex: 'name', title: '群组集名称' },
              { dataIndex: 'description', title: '描述' },
              {
                dataIndex: 'contents',
                title: '群组优先级',
                render: (contents) => <ListItemPopover contents={contents} />,
              },
              { dataIndex: 'creatorName', title: '创建者' },
              {
                title: '创建时间/最后更新时间',
                width: '24%',
                dataIndex: 'dateCreated',
                render: (dateCreated, { lastUpdated }) => (
                  <>
                    <div>创建于：{moment(dateCreated).format('YYYY-MM-DD HH:mm:ss')}</div>
                    <div>更新于：{moment(lastUpdated).format('YYYY-MM-DD HH:mm:ss')}</div>
                  </>
                ),
              },
              {
                dataIndex: 'action',
                title: '操作',
                render: (_, item) => {
                  return (
                    <Table.TableButton
                      buttons={[
                        {
                          text: '编辑',
                          onClick: () => setEditor(item),
                          icon: 'edit',
                        },
                        {
                          text: '删除',
                          icon: 'delete',
                          danger: true,
                          popUp: {
                            title: '确定要删除该群组集吗？',
                            onConfirm: async () => {
                              await ListService.priority.remove(item.id);
                              getCollection();
                            },
                          },
                        },
                      ]}
                    />
                  );
                },
              },
            ]}
            searchOptions={{
              placeholder: '搜索群组集名称',
              onSearch: getCollection,
            }}
          />
        )}
      </Layout.Content>
    </Layout>
  );
}

const listIdNameMap = {};
export function useListIdNameMap({ idList }) {
  const ids = idList.filter((id) => !listIdNameMap[id]);
  const [loading, setLoading] = useState(ids.length > 0);

  async function getListIdNames() {
    if (ids.length === 0) {
      return;
    }

    setLoading(true);
    const { rows } = await ListService.queryListByFolder({ ids, op: 'IN', rows: 50 });

    for (const { id, name } of rows) {
      listIdNameMap[id] = name;
    }

    setLoading(false);
  }

  useEffect(() => {
    getListIdNames();
  }, [ids]);

  return { loading, listIdNameMap, setLoading };
}
