import { Form, Row, Col } from '@convertlab/c-design';
import React, { useContext } from 'react';
import InputNumberPostfix from '../settings/InputNumberPostfix';
import ColorPicker from './ColorPicker';
import FontSelector from './FontSelector';
import './ModuleSetting.less';

const FormContext = React.createContext({});

export function FormContextProvider({ setting, onChange, children, className }) {
  return (
    <FormContext.Provider value={{ setting, onChange }}>
        <Form
          // labelCol={{ span: 8 }}
          // wrapperCol={{ span: 16 }}
          layout="vertical"
          className={`module-setting ${className}`}
          style={{ alignItems:'unset' }}
        >
          {children}
        </Form>
    </FormContext.Provider>
  );
}

export const FormItem = ({ children, label, dataIndex, firstLineText }) => {
  const { setting, onChange } = useContext(FormContext);
  const Comp = children?.type;

  const className = firstLineText ? '' : 'cl-form-item-first-line-input';
  return (
    <Form.Item label={label} colon={!!label} className={className}>
      {Comp && (
        <Comp
          value={setting[dataIndex]}
          onChange={(value) => onChange({ [dataIndex]: value })}
          {...children.props}
        />
      )}
    </Form.Item>
  );
};

export function GlobalSetting(props) {
  // const onValueChange = (key) => (value) => props.onChange({ [key]: value });
  const columns = props.setting.columns;
  const onValueChange = function (key) {
    return function(value){
      console.log(key,value,props)
      return props.onChange({ ...props.setting, [key]: value })
    }

  }

  return (
    <FormContextProvider {...props}>
      <FormItem label="邮件宽度" dataIndex="width">
        <InputNumberPostfix />
      </FormItem>
      <FormItem label="默认字体" dataIndex="fontFamily">
        <FontSelector className="-line" />
      </FormItem>
      <FormItem label="背景色" dataIndex="backgroundColor">
        <ColorPicker  value={props.setting.backgroundColor}  onChange={onValueChange('backgroundColor')}/>
      </FormItem>

    </FormContextProvider>
  );
}
