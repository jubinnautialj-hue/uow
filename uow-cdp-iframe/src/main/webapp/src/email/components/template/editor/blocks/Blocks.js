import React, { useContext } from 'react';
import { DropTarget, DragSource } from 'react-dnd';
import { Row, Button } from '@convertlab/c-design';
import { EditorContext } from '../../TemplateEditor';
import './Blocks.less';

const CLASS_PREFIX = 'module-preview-block';

const TYPE_DESC = {
  Structure: '结构块',
  Content: '内容块',
};

export function Line({ type, isOver, canDrop, connectDropTarget }) {
  const isActive = isOver && canDrop;

  let opacity = 0;
  const display = canDrop ? 'block' : 'none';
  if (isActive) {
    opacity = 1;
  } else if (isOver) {
    opacity = 0.8;
  }

  return connectDropTarget(
    <div
      data-content="放置在这里"
      style={{ opacity: opacity, display }}
      className={`${CLASS_PREFIX}-insert-line-${type}`}
    ></div>
  );
}

function EmptyBlock({ category, isOver, canDrop, connectDropTarget, style }) {
  let color = style.color;
  let borderStyle = style.borderStyle;
  let borderColor = style.borderColor;
  let background = style.background;

  const primaryColor = '#3b95ff';
  if (canDrop && isOver) {
    background = primaryColor;
    color = '#fff';
    borderStyle = 'solid';
  } else if (isOver) {
    borderColor = primaryColor;
    color = primaryColor;
  }

  return connectDropTarget(
    <div
      className={`${CLASS_PREFIX}-empty`}
      style={{ ...style, color, borderStyle, borderColor, background }}
    >
      拖放{TYPE_DESC[category]}到这里
    </div>
  );
}

export default function Block({
  category,
  position,
  content = null,
  isFocus,
  readOnly,
  style,
  componentType,
}) {
  const { current, setCurrent, actionMap } = useContext(EditorContext);

  if (readOnly) {
    return content;
  }

  const onDrop = (offset) => ({ isDragging, ...props }) => {
    const insert = actionMap[category].insert;
    const move = actionMap[category].move;
    const { index, row, col } = position;
    if (category === 'Structure') {
      if (isDragging) {
        move(current.index, index + offset);
      } else {
        const { widthList } = props;
        insert(index + offset, {
          widthList,
        });
      }
    } else if (category === 'Content') {
      if (isDragging) {
        move(current, { ...position, row: row + offset });
      } else {
        const { componentType } = props;
        insert(index, col, row + offset, {
          componentType,
        });
      }
    }
  };

  if (content) {
    const className = isFocus ? 'module-preview-focus' : '';
    const DropLine = getDropTarget(category, Line);

    const DragButton = getDragSource(
      category,
      ['component', 'isDragging'],
      ({ component, isDropped }) => {
        return isDropped ? component : <Button type="circle" icon="drag" />;
      }
    );

    return (
      <div className={className} data-category={category}>
        <div
          className={CLASS_PREFIX}
          onClick={(e) => {
            e.stopPropagation();
            setCurrent({ ...position, category });
          }}
        >
          <DropLine onDrop={onDrop(0)} type="before" />
          <div
            className={`${CLASS_PREFIX}-content-container`}
            data-component-type={componentType || ''}
          >
            {content}
          </div>
          <DropLine onDrop={onDrop(1)} type="after" />
        </div>
        {isFocus && (
          <Row type="flex" className="module-preview-controls">
            <Button
              type="circle"
              icon="copy"
              onClick={(e) => {
                e.stopPropagation();
                const copy = actionMap[category].copy;
                const { index, col, row } = position;
                copy(index, col, row);
              }}
            />
            <Button
              type="circle"
              icon="delete"
              onClick={(e) => {
                e.stopPropagation();
                const remove = actionMap[category].remove;
                const { index, col, row } = position;
                remove(index, col, row);
              }}
            />
            <DragButton component={content} isDragging />
          </Row>
        )}
      </div>
    );
  } else {
    const Empty = getDropTarget(category, EmptyBlock);
    return <Empty onDrop={onDrop(0)} category={category} style={style} />;
  }
}

export function getDropTarget(category, Comp) {
  return DropTarget(
    category,
    {
      drop(props, monitor) {
        props.onDrop(monitor.getItem());
      },
    },
    (connect, monitor) => ({
      connectDropTarget: connect.dropTarget(),
      isOver: monitor.isOver(),
      canDrop: monitor.canDrop(),
    })
  )(Comp);
}

export function getDragSource(category, dragKeys, Comp) {
  return DragSource(
    category,
    {
      beginDrag: (props) => {
        const newProps = {};
        for (const key of dragKeys) {
          newProps[key] = props[key];
        }
        return newProps;
      },
    },
    (connect, monitor) => ({
      connectDragSource: connect.dragSource(),
      isDragging: monitor.isDragging(),
    })
  )(function ({ isDragging, isDropped, connectDragSource, ...props }) {
    const opacity = isDragging ? 0.4 : 1;
    return connectDragSource(
      <div style={{ opacity }}>
        <Comp {...props} isDropped={isDropped} />
      </div>
    );
  });
}
