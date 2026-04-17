/**
 * Created by huangling on 24/10/2017.
 */

import { Checkbox, Col, Input, message, Radio, Row, Tooltip, Icon } from '@convertlab/c-design';
import React, {
  Component,
  useImperativeHandle,
  useRef,
  useState,
  forwardRef,
  useEffect,
} from 'react';
import './TextOptions.less';
const { TextArea } = Input;
const RadioGroup = Radio.Group;

const OPTION_TYPE = {
  LABEL: 'label',
  LABEL_ID: 'label_id',
};

export default class TextOptions extends Component {
  componentWillMount() {
    this.state = {
      optionType: OPTION_TYPE.LABEL,
      labels: '',
      ids: '',
    };
  }

  componentDidMount() {
    this.updateOption(this.props);
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.options !== this.props.options) {
      this.updateOption(nextProps);
    }
  }

  updateOption = ({ options = [] }) => {
    let { optionType, labels, ids } = this.state;
    if (options && options[0]) {
      if (options[0].value !== options[0].label) {
        optionType = OPTION_TYPE.LABEL_ID;
      }

      if (optionType === OPTION_TYPE.LABEL) {
        labels = options.map((t) => t.label).join('\n');
      } else {
        labels = options.map((t) => t.label).join('\n');
        ids = options.map((t) => t.value).join('\n');
      }
      this.setState({ optionType, labels, ids });
    }
  };

  onLabelsChange = (e) => this.setState({ labels: e.target.value });

  onIdsChange = (e) => this.setState({ ids: e.target.value });

  onOptionTypeChange = (e) => this.setState({ optionType: e.target.value });

  onConfirm = () => {
    const { labels, ids, optionType } = this.state;
    const labelList = labels
      .split('\n')
      .map((l) => l.trim())
      .filter((l) => l);
    const idList = ids
      .split('\n')
      .map((l) => l.trim())
      .filter((l) => l);

    if (labelList.length === 0) {
      message.error('请输入名称');
      return false;
    } else if (_.uniq(labelList).length !== labelList.length) {
      message.error('名称不能重复');
      return false;
    }

    if (optionType === OPTION_TYPE.LABEL) {
      return labelList.map((k) => ({ value: k, label: k }));
    } else {
      if (idList.length === 0) {
        message.error('请输入ID');
        return false;
      } else if (_.uniq(idList).length !== idList.length) {
        message.error('ID不能重复');
        return false;
      } else if (idList.length !== labelList.length) {
        message.error('ID和名称数量不一致');
        return false;
      } else {
        return labelList.map((label, i) => ({
          value: idList[i],
          label,
        }));
      }
    }
  };

  render() {
    const { labels, ids, optionType } = this.state;
    const {
      labelTips = '如【喜欢的国家】：中国，美国，日本',
      idTips = '如【喜欢的国家】，值有：CN、US、JP，可选项名称填写：中国、美国、日本，ID填写：CN、US、JP，这样筛选和分析的时候支持显示对应的名称',
    } = this.props;

    return (
      <div className="text-options-editor">
        <RadioGroup onChange={this.onOptionTypeChange} value={optionType}>
          <Radio value={OPTION_TYPE.LABEL}>
            仅名称
            <Tooltip title={labelTips}>
              <Icon type="question-circle-o" />
            </Tooltip>
          </Radio>
          <Radio value={OPTION_TYPE.LABEL_ID}>
            名称和ID
            <Tooltip title={idTips}>
              <Icon type="question-circle-o" />
            </Tooltip>
          </Radio>
        </RadioGroup>

        <Row>
          <Col span={optionType === OPTION_TYPE.LABEL_ID ? 12 : 24}>
            <div hidden={optionType !== OPTION_TYPE.LABEL_ID}>名称列表</div>
            <TextArea
              style={{ overflow: 'hidden' }}
              onChange={this.onLabelsChange}
              autosize={{ minRows: 6 }}
              value={labels}
              placeholder="请输入名称，每行一个"
              className="-line-start"
            />
          </Col>
          {optionType === OPTION_TYPE.LABEL_ID && (
            <Col span={12}>
              <div>ID列表</div>
              <TextArea
                style={{ overflow: 'hidden' }}
                onChange={this.onIdsChange}
                autosize={{ minRows: 6 }}
                value={ids}
                placeholder="请输入ID，每行一个"
                className="-line-end"
              />
            </Col>
          )}
        </Row>
      </div>
    );
  }
}

export const TextOptionsWithTrigger = forwardRef(function TextOptionsWithTrigger({ options }, ref) {
  const [enabled, setEnabled] = useState(false);
  const textOptions = useRef();

  useImperativeHandle(ref, () => ({
    onConfirm: () => {
      if (enabled) {
        return textOptions.current.onConfirm();
      } else {
        return [];
      }
    },
  }));

  useEffect(() => {
    setEnabled(options && options[0]);
  }, [options]);

  return (
    <>
      <Checkbox
        onClick={(e) => setEnabled(e.target.checked)}
        checked={enabled}
        style={{ marginRight: 15 }}
      >
        增加可选项
      </Checkbox>
      {enabled && <TextOptions ref={textOptions} options={options} />}
    </>
  );
});
