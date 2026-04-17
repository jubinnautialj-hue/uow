import { Row, Switch, Select, Form, Col } from '@convertlab/c-design';
import React, { useEffect, useState } from 'react';
import './BorderSetting.less';
import ColorPicker from './ColorPicker';
const DESC = ['上边框', '右边框', '下边框', '左边框'];
import InputNumberPostfix from './InputNumberPostfix';

function Border({ value, onChange }) {
  let border = value?.split(' ') || [];
  // if (border.join("") === "") {
  //   border = ["0px", "solid", "#fff"]
  // }
  return (
    <>
      <Col>
        <ColorPicker value={border[2]} onChange={(color) => onChange({ color })}/>
      </Col>
      <Col>
        <InputNumberPostfix value={border[0]} onChange={(width) => onChange({ width })} />
      </Col>
      <Col className="border-setting">
        <Select
          style={{ width: 100 }}
          value={border[1]}
          className="-line"
          onChange={(style) => onChange({ style })}
          getPopupContainer={() => document.getElementsByClassName('border-setting')[0]}
        >
          {['solid', 'dashed', 'dotted'].map((t) => (
            <Select.Option value={t} title={t}></Select.Option>
          ))}
        </Select>
      </Col>
    </>
  );
}
export default function BorderSetting({ value = {}, onChange }) {
  const { border = '1px solid #fff', borderWidth = '', borderStyle = '', borderColor = '' } = value;
  const [showAllSides, setShowAllSides] = useState(!border);
  
  const [widthList, setWidthList] = useState(borderWidth.split(' '));
  const [styleList, setStyleList] = useState(borderStyle.split(' '));
  const [colorList, setColorList] = useState(borderColor.split(' '));

  const sides = [];
  if (showAllSides) {
    for (const i in new Array(4).fill(0)) {
      if (!widthList[i]) {
        widthList[i] = '0px';
      }
      if (!styleList[i]) {
        styleList[i] = 'solid';
      }
      if (!colorList[i]) {
        colorList[i] = '#fff';
      }
      sides.push(`${widthList[i]} ${styleList[i]} ${colorList[i]}`);
    }
  }

  useEffect(() => {
    if (showAllSides) {
      onChange({
        borderWidth: widthList.join(' '),
        borderStyle: styleList.join(' '),
        borderColor: colorList.join(' '),
      });
    }
  }, [widthList, styleList, colorList]);
  return (
    <>
      <p style={{ marginBottom: 5 }}>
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
            <
              // label={DESC[i]}
              // labelCol={{ span: 8 }}
              // wrapperCol={{ span: 16 }}
              // className="-marginLeftCol8 cl-form-item-first-line-input"
              >
              <p style={{ color: '#5281b6', margin: "10px 0 0 0" }}>{DESC[i]} </p>
              <Row type="flex" align="middle" gutter={10}>
                <Border
                  key={i}
                  value={side}
                  onChange={(props) => {
                   
                    if (props.width) {
                      setWidthList(widthList.map((w, index) => (index === i ? props.width : w)));
                    } else if (props.style) {
                      setStyleList(styleList.map((w, index) => (index === i ? props.style : w)));
                    } else if (props.color) {
                      setColorList(colorList.map((w, index) => (index === i ? props.color : w)));
                    }
                  }}
                />
              </Row>

            </>
          );
        })
      ) : (
          <Row type="flex" align="middle" gutter={10}>
            <Border
              value={border}
              onChange={(props) => {
                const [width, style, color] = border?.split(' ');
                onChange({
                  border: `${props.width || width} ${props.style || style} ${props.color || color}`,
                });
              }}
            />
          </Row>

        )}
    </>
  );
}
