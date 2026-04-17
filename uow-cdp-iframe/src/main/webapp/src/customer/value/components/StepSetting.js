import React from 'react';
import { withRouter } from 'react-router';
import { connectComponent } from '../store/reduxUtility';

import { Steps, Button, message } from 'antd';
const Step = Steps.Step;

class StepSetting extends React.Component {
  constructor(props) {
    super(props);
  }

  nextStep = () => {
    this.props.nextStep();
  };

  prevStep = () => {
    this.props.prevStep();
  };

  render() {
    const { currentStep, nextStep, prevStep } = this.props;

    const steps = [
      {
        title: '打分设置',
        content: 'ScoringSetting',
      },
      {
        title: '打分试算',
        content: 'ScoringTrial',
      },
      {
        title: '结果预览',
        content: 'ResultPreview',
      },
    ];

    return (
      <div>
        <div className="steps-action">
          {currentStep < steps.length - 1 && (
            <Button type="primary" onClick={() => nextStep()}>
              下一步
            </Button>
          )}
          {currentStep === steps.length - 1 && (
            <Button type="primary" onClick={() => message.success('Processing complete!')}>
              应用
            </Button>
          )}
          {currentStep > 0 && (
            <Button style={{ marginLeft: 8 }} onClick={() => prevStep()}>
              上一步
            </Button>
          )}
        </div>
        <Steps size="small" current={currentStep}>
          {steps.map((item) => (
            <Step key={item.title} title={item.title} />
          ))}
        </Steps>
        <div className="steps-content">{steps[currentStep].content}</div>
      </div>
    );
  }
}

export default connectComponent({
  component: withRouter(StepSetting),
  stateProps: ['currentStep'],
  actionProps: ['nextStep', 'prevStep'],
});
