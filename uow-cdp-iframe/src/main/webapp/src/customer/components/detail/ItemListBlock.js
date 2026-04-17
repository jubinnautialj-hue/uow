import { Card, Empty, Icon } from '@convertlab/c-design';
import React from 'react';
import './ItemListBlock.less';

export default function ItemListBlock({ children, editable, className = '', ...props }) {
  const classes = ['cl-section-card', 'ant-card-no-head', 'item-list-block'];

  if (editable) {
    classes.push('editable');
  }

  if (className) {
    classes.push(className);
  }

  return (
    <Card className={classes.join(' ')} {...props}>
      {children}
      {children.length === 0 && <Empty image={<Icon.svg.empty />} />}
    </Card>
  );
}
