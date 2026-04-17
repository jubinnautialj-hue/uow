import { Icon, Table } from '@convertlab/c-design';
import { service, urls } from '@convertlab/ui-common';
import React, { useState } from 'react';
import { DndProvider, DragSource, DropTarget } from 'react-dnd';
import { HTML5Backend } from 'react-dnd-html5-backend';
import CustomerUdfForm from './CustomerUdfForm';
import './DragSortingTable.less';
import DelMetaDialog from './DelMetaDialog';
const MetaService = service.meta.meta;

const DataType = {
  Text: '文字',
  Number: '数值',
  Date: '日期',
  DateTime: '日期和时间',
  Boolean: '是或否',
  LookupRef: '查找关系',
};

const DataTypeMaxCount = {
  Text: 80,
  Number: 20,
  Date: 20,
  DateTime: 20,
  LookupRef: 2,
};

const READONLY_PROPS = [
  'id',
  'lastUpdated',
  'stage',
  'dateJoin',
  'createFromName',
  'createMethod',
  'referrer',
  'referrerName',
  'isMember',
];

const hideMap = {
  mobileVerified: true,
  emailVerified: true,
  notAcceptSMS: true,
  notAcceptEmail: true,
};

const DIALOG_TYPE = {
  EDIT: 'edit',
  DELETE: 'delete',
};

let draggingIndex = -1;
const BodyRow = ({ isOver, connectDragSource, connectDropTarget, moveRow, ...restProps }) => {
  const style = { ...restProps.style, cursor: 'move' };

  let { className } = restProps;
  if (isOver) {
    if (restProps.index > draggingIndex) {
      className += ' drop-over-downward';
    }
    if (restProps.index < draggingIndex) {
      className += ' drop-over-upward';
    }
  }

  return connectDragSource(
    connectDropTarget(<tr {...restProps} className={className} style={style} />)
  );
};

const rowSource = {
  beginDrag(props) {
    draggingIndex = props.index;
    return {
      index: props.index,
    };
  },
};
const rowTarget = {
  drop(props, monitor) {
    const dragIndex = monitor.getItem().index;
    const hoverIndex = props.index;

    // Don't replace items with themselves
    if (dragIndex === hoverIndex) {
      return;
    }

    // Time to actually perform the action
    props.moveRow(dragIndex, hoverIndex);

    monitor.getItem().index = hoverIndex;
  },
};
const DraggableBodyRow = DropTarget('row', rowTarget, (connect, monitor) => ({
  connectDropTarget: connect.dropTarget(),
  isOver: monitor.isOver(),
}))(
  DragSource('row', rowSource, (connect) => ({
    connectDragSource: connect.dragSource(),
  }))(BodyRow)
);

export default function DragSortingTable({
  loadData,
  metas,
  mores,
  editable,
  onSearch,
  lookupOptions,
  udoEnable,
}) {
  const [loading, setLoading] = useState(false);
  const [showDialog, setShowDialog] = useState({});

  const dataSource = [
    {
      divider: true,
      title: (
        <div className="primary-title">
          <Icon type="star" theme="filled" />
          常用属性
        </div>
      ),
    },
  ]
    .concat(metas)
    .concat([
      {
        divider: true,
        title: (
          <div className="info-title">
            <Icon type="star" />
            非常用属性
          </div>
        ),
      },
    ])
    .concat(mores)
    .filter((x) => !hideMap[x.name]);

  async function moveRow(dragIndex, hoverIndex) {
    const dragRow = dataSource[dragIndex];

    dataSource.splice(dragIndex, 1);
    dataSource.splice(hoverIndex, 0, dragRow);

    if (hoverIndex > dragIndex) {
      if (hoverIndex >= metas.length) {
        dragRow.regular = false;
      }
    } else {
      if (hoverIndex <= metas.length) {
        dragRow.regular = true;
      }
    }

    await updateRows();
  }

  async function updateRows() {
    const regularMap = {};
    const orderMap = {};

    for (let i = 0; i < dataSource.length; i++) {
      const { regular, name } = dataSource[i];
      if (name) {
        regularMap[name] = !!regular;
        orderMap[name] = i;
      }
    }
    setLoading(true);
    await MetaService.setLayout({
      regular: regularMap,
      order: orderMap,
      invisible: {},
    });

    await loadData();
    setLoading(false);
  }

  function renderName(meta) {
    const classes = [];
    if (meta.isAttr) {
      classes.push('warning-element');
    } else {
      classes.push('info-element');
    }

    if (!meta.frontendEditable) {
      classes.push('disabled-element');
    }

    let label = meta.label;
    switch (meta.name) {
      case 'mobile':
        label = `${meta.label} - 手机号码是否验证`;
        break;
      case 'email':
        label = `${meta.label} - 邮箱是否验证`;
        break;
    }

    let dataType = '';

    if (!meta.frontendEditable) {
      dataType += '（只读）';
    }

    if (meta.type === 'CustomerSource' || meta.type === 'CustomerContentName') {
      dataType = (
        <span>
          {dataType}
          <a href={`${urls.customer_source}`} target="_blank">
            （管理来源）
          </a>
        </span>
      );
    }

    let icon;
    if (meta.type === 'Text' || meta.innerType === 'String') {
      icon = 'cl:wenben';
    } else if (
      meta.type === 'Number' ||
      meta.innerType === 'Decimal' ||
      meta.innerType === 'Integer' ||
      meta.innerType === 'Byte'
    ) {
      icon = 'cl:shuzhi';
    } else if (meta.type === 'Boolean') {
      icon = 'cl:zhuangtaiqiehuan';
    } else if (meta.type === 'Date') {
      icon = 'cl:rili';
    } else if (meta.type === 'DateTime') {
      icon = 'cl:shijian';
    }

    return (
      <div className={classes.join(' ')}>
        <span>
          <Icon className="element-type-icon" type={icon} />
          {label}
        </span>
        <span>{dataType}</span>
      </div>
    );
  }

  function renderActions(meta) {
    const starButton = {
      tooltip: meta.regular ? '设为非常用' : '设为常用',
      onClick: () => {
        const regular = meta.regular;
        meta.regular = !regular;
        const index = dataSource.findIndex((r) => r.name === meta.name);
        if (regular) {
          dataSource.push(meta);
        } else {
          dataSource.splice(metas.length + 1, 0, meta);
        }

        dataSource.splice(index, 1);
        updateRows();
      },
      icon: meta.regular ? 'cl:bd_pingfen' : 'star',
      disabled: ['name', 'gender', 'mobile', 'email'].includes(meta.name),
    };

    const editButton = {
      tooltip: '编辑',
      icon: 'edit',
      disabled: !(READONLY_PROPS.indexOf(meta.name) === -1 || meta.udo || meta.isAttr),
      onClick: () => setShowDialog({ type: DIALOG_TYPE.EDIT, udf: meta }),
    };

    const deleteButton = {
      tooltip: '删除',
      icon: 'delete',
      disabled: !meta.isAttr,
      danger: true,
      onClick: () => setShowDialog({ type: DIALOG_TYPE.DELETE, udf: meta }),
      className: 'ant-btn-link-danger',
    };

    return <Table.TableButton buttons={[editButton, starButton, deleteButton]} />;
  }

  const tableProps = {
    columns: [
      {
        dataIndex: 'title',
        render: (_, meta) => {
          if (meta.divider) {
            return {
              props: {
                colSpan: editable ? 3 : 2,
              },
              children: meta.title,
            };
          } else {
            return renderName(meta);
          }
        },
      },
      {
        dataIndex: 'name',
        render: (name, meta) => {
          return meta.divider
            ? {
                props: {
                  colSpan: 0,
                },
                value: '11',
              }
            : `ID: ${name}`;
        },
      },
      editable && {
        dataIndex: 'actions',
        width: 100,
        render: (_, meta) => {
          return meta.divider
            ? {
                props: {
                  colSpan: 0,
                },
                value: '11',
              }
            : renderActions(meta);
        },
      },
    ].filter((t) => t),
    dataSource,
    tableActions: [
      {
        onClick: () => window.open(`${urls.help}?helpPath=/hc/kb/article/1020607`, '_blank'),
        icon: 'question-circle',
        className: 'cl-help',
        text: '相关说明',
      },
      editable && {
        text: '新建',
        icon: 'plus-circle',
        onClick: () => setShowDialog({ type: DIALOG_TYPE.EDIT }),
      },
    ].filter((t) => t),
    searchOptions: {
      placeholder: '请输入属性名称或ID',
      onSearch: onSearch,
    },
    pagination: false,
    showHeader: false,
    className: 'drag-sorting-table',
    loading,
  };

  function renderDialog() {
    if (showDialog.type === DIALOG_TYPE.EDIT) {
      const getLeftCountMap = () => {
        const leftCountMap = {};
        Object.keys(DataType).map((type) => {
          leftCountMap[type] = 0;
        });

        metas
          .concat(mores)
          .filter((m) => m.isAttr)
          .map((m) => leftCountMap[m.type]++);

        Object.keys(DataTypeMaxCount).map((type) => {
          leftCountMap[type] = DataTypeMaxCount[type] - leftCountMap[type];
        });

        leftCountMap.Date = leftCountMap.DateTime + leftCountMap.Date - DataTypeMaxCount.DateTime;
        let otherTypeCount = 0;
        Object.keys(leftCountMap).map((type) => {
          if (!DataTypeMaxCount[type]) {
            otherTypeCount += leftCountMap[type];
          }
        });

        leftCountMap.Text = leftCountMap.Text - otherTypeCount - leftCountMap.LookupRef;
        return leftCountMap;
      };

      return (
        <CustomerUdfForm
          udf={showDialog.udf}
          leftCountMap={getLeftCountMap()}
          onSave={async () => {
            setLoading(true);
            await loadData();
            setLoading(false);
          }}
          onClose={() => setShowDialog({})}
          category="customer"
          lookupOptions={lookupOptions}
          udoEnable={udoEnable}
        />
      );
    } else if (showDialog.type === DIALOG_TYPE.DELETE) {
      return (
        <DelMetaDialog
          meta={showDialog.udf}
          onClose={() => setShowDialog({})}
          onConfirm={async () => {
            setLoading(true);
            await loadData();
            setLoading(false);
          }}
        />
      );
    }
  }
  return (
    <>
      {editable ? (
        <DndProvider backend={HTML5Backend}>
          <Table
            {...tableProps}
            components={{
              body: {
                row: DraggableBodyRow,
              },
            }}
            onRow={(record, index) => ({
              index,
              moveRow: moveRow,
            })}
          />
        </DndProvider>
      ) : (
        <Table {...tableProps} />
      )}
      {renderDialog()}
    </>
  );
}
