import { Form, Switch, Row, Col } from '@convertlab/c-design';
import React, { useState } from 'react';
import InputNumberPostfix from './InputNumberPostfix';
import "./PaddingSetting.less";

const DESC = ['上', '右', '下', '左'];
export default function PaddingSetting({ value, onChange }) {
  const valueString = value == '' || value == null ? '' : value.replace(/px/g, '');
  const [showAllSides, setShowAllSides] = useState(valueString.split(' ').length > 1);
  const sides =
    valueString.split(' ').length === 1 ? new Array(4).fill(valueString) : valueString.split(' ');

  return (
    <>
      <p style={{ marginBottom: 0 }}>
        <Switch
          checkedChildren="四边单独设置"
          unCheckedChildren="四边统一设置"
          checked={showAllSides}
          onChange={() => setShowAllSides(!showAllSides)}
        />
      </p>
      {showAllSides ? (
        sides.map((side, i) => {
          return (
            <Col>
              <Row type="flex" align="middle" gutter={[10, 10]}>
                <Col style={{ color: '#5281b6', marginRight: 10 }}>{DESC[i]} </Col>
                <Col>
                  <InputNumberPostfix
                    min={0}
                    value={side}
                    onChange={(v) => {
                      const vals = sides.map((num, index) => (index === i ? v : `${num}px`)).join(' ');
                      console.log('vals',vals);
                      onChange(vals);
                    }}
                  />
                </Col>
              </Row>
            </Col>
          );
        })
      ) : (
          <Col>
            <InputNumberPostfix value={valueString} onChange={v => {
              console.log('v',v);
              onChange(v);
            }} />

          </Col>
        )}
    </>
  );
}
