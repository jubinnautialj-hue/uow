import { util } from '@convertlab/ui-common';
import React from 'react';
import { Row, Col } from '@convertlab/c-design';
const { GOODS_DISPLAY } = util;

const Info = ({ count, id, label, url }) => {
  if (id) {
    if (typeof count !== 'object') {
      count = count != null && `${label}人数：${count}`;
    }
    return (
      <Row type="flex" justify="space-between">
        <Col>{count}</Col>
        <Col>
          {url && id && (
            <a href={`/application/${url}`} target="_blank">
              {`查看${label}详情`}
            </a>
          )}
        </Col>
      </Row>
    );
  } else {
    return null;
  }
};

export const GoodsGroupInfo = ({ count, id }) => (
  <Info
    count={count}
    id={id}
    label={`${GOODS_DISPLAY.name}群组`}
    url={`goods/index.html#/groupdetail/${id}`}
  />
);
