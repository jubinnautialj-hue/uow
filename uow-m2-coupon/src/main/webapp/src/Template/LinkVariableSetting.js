import React, { useState, useEffect } from 'react';
import { IconButton } from '@convertlab/uilib';
import { Row, Col, Input, Checkbox, Alert, Icon, Button } from 'antd';
// import CustomerPropsDialog from './CustomerPropsDialog';
// import './LinkVariableSetting.less';
var CustomerPropsDialog = require('@convertlab/ui-common').dialog.CustomerPropsDialog;


const getUrlParts = (href) => {
  const url = { path: '', query: '', hash: '' };
  let key = 'path';

  for (const parts of Array.from(href)) {
    if (parts === '?' && key !== 'hash') {
      key = 'query';
    } else if (parts === '#') {
      key = 'hash';
    }

    url[key] += parts;
  }

  return url;
};

const getFullHref = (params, href = '') => {
  const { path, query, hash } = getUrlParts(href);

  const paramsList = [];
  if (query.slice(1)) {
    query
      .slice(1)
      .split('&')
      .map((params) => {
        if (params) {
          const [key, value = ''] = params.split('=');
          if (!value.startsWith('${') || !value.endsWith('}')) {
            paramsList.push(params);
          }
        } else {
          paramsList.push(params);
        }
      });
  }

  let queryStr = '';
  const usedKeyMap = {};
  params.forEach((p) => {
    if (p.key && p.value) {
      usedKeyMap[p.key] = `${p.key}=${p.value}`;
    }
  });

  const argumentList = paramsList.concat(Object.values(usedKeyMap));

  if (argumentList.length > 0) {
    queryStr = `?${argumentList.join('&')}`;
  } else if (query.startsWith('?')) {
    queryStr = '?';
  }

  return `${path}${queryStr}${hash}`;
};

const splitUrlAndParams = (href = '', variableList = []) => {
  const { path, query, hash } = getUrlParts(href);
  const paramsList = [];
  const variableMap = variableList.reduce((vMap, v) => ({ ...vMap, [v.id]: v }), {});
  if (query.slice(1)) {
    query
      .slice(1)
      .split('&')
      .map((params) => {
        const [key, value = ''] = params.split('=');
        if (value.startsWith('${') && value.endsWith('}')) {
          variableMap[key] = { key, value };
        } else {
          paramsList.push(params);
        }
      });
  }

  let queryStr = '';
  if (paramsList.length > 0) {
    queryStr = `?${paramsList.join('&')}`;
  } else if (query.startsWith('?')) {
    queryStr = '?';
  }

  variableList = Object.values(variableMap).map((v, i) => ({ ...v, id: `${v.key}_${i}` }));

  return [`${path}${queryStr}${hash}`, variableList];
};

const ClassPrefix = 'link-variable-setting';

const LinkVariableSetting = (props) => {
  const { link, onChange, enabledTypes = ['customer'], variables = [] } = props;

  const [variableList, setVariableList] = useState(variables);
  const [showParamsSetting, setShowParamsSetting] = useState(link && variables.length > 0);
  const [showPropsSettingDialog, setShowPropsSettingDialog] = useState(false);

  useEffect(() => {
    setVariableList(variables);
    setShowParamsSetting(link && variableList.length > 0);
  }, [props.variables]);

  const toggleShowParamsSetting = () => {
    const show = !showParamsSetting;
    setShowParamsSetting(show);
    if (!show) {
      setVariableList([]);
      onChange([]);
    }
  };

  const onShowParamsValueDialog = (params) => {
    const { id, value } = params;
    setShowPropsSettingDialog({
      id: id,
      wrapper: value ? { innerText: value } : undefined,
    });
  };

  const onRemoveParams = (id) => onChange(variableList.filter((p) => p.id !== id));
  const onAddParams = () =>
    setVariableList(variableList.concat({ id: Date.now() + '_' + variableList.length }));

  const onEditParams = (id, key, value) => {
    for (const params of variableList) {
      if (params.id === id) {
        params[key] = value;
        if (params.key && params.value) {
          onChange(variableList);
        } else {
          setVariableList([...variableList]);
        }
        break;
      }
    }
  };

  const params = variableList.filter((v) => v.value && v.key);

  if (variableList.length === 0 && showParamsSetting) {
    onAddParams();
  }

  return (
    <>
      <Row type="flex" align="middle" className={ClassPrefix}>
        <Checkbox disabled={!link} checked={showParamsSetting} onChange={toggleShowParamsSetting}>
          插入变量
        </Checkbox>
        <IconButton
          text={
            <>
              <div>你可以在链接后面将客户相关信息作为变量插入，</div>
              <div>{'客户访问时将替换为客户对应信息。比如key:name，value:${name}'}</div>
            </>
          }
          icon="question-circle-o"
          theme="filled"
        />
      </Row>
      {!!showParamsSetting && (
        <div className="inner-content">
          {params.length > 0 && (
            <div className={`${ClassPrefix}-link-desc`}>
              加参后链接：{getFullHref(params, link)}
            </div>
          )}
          {variableList.map((params) => {
            const { key, value, id } = params;
            return (
              <Row type="flex" align="middle" className={`${ClassPrefix}-list-item`}>
                <Col span={2}>key</Col>
                <Col span={9}>
                  <Input value={key} onChange={(e) => onEditParams(id, 'key', e.target.value)} />
                </Col>
                <Col span={1}>: </Col>
                <Col span={2}>value</Col>
                <Col span={9}>
                  <Button
                    className={`${ClassPrefix}-button`}
                    icon={value ? undefined : 'file-text'}
                    ghost={!value}
                    type={value ? 'default' : 'primary'}
                    onClick={() => onShowParamsValueDialog(params)}
                  >
                    {value ? value : '插入变量'}
                  </Button>
                </Col>
                <Col span={1}>
                  <IconButton icon="close" danger onClick={() => onRemoveParams(id)} />
                </Col>
              </Row>
            );
          })}
          <Col offset={2}>
            <IconButton text="添加客户变量" icon="plus-circle" both onClick={onAddParams} />
          </Col>
          {showPropsSettingDialog && (
            <CustomerPropsDialog
              enabledTypes={enabledTypes}
              onClose={() => setShowPropsSettingDialog(false)}
              insert={(value) => onEditParams(showPropsSettingDialog.id, 'value', value)}
              showDefaultValue={false}
              wrapper={showPropsSettingDialog.wrapper}
            />
          )}
        </div>
      )}
    </>
  );
};

const LinkSetting = (props) => {
  const { value, onChange, enabledTypes } = props;

  const [href, variables] = splitUrlAndParams(value);

  return (
    <>
      <Input
        onChange={(e) => {
          const [newHref, newVariables] = splitUrlAndParams(e.target.value);
          onChange(getFullHref(variables.concat(newVariables), newHref));
        }}
        value={href}
      />
      <LinkVariableSetting
        link={value}
        enabledTypes={enabledTypes}
        variables={variables}
        onChange={(variableList) => onChange(getFullHref(variableList, href))}
      />
    </>
  );
};

export default LinkVariableSetting;
export { LinkSetting, splitUrlAndParams, getFullHref };
