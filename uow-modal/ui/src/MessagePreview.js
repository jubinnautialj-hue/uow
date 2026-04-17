import React from 'react';
import { Form, Row, Col } from '@convertlab/c-design';
import './MessagePreview.less';

export function MessagePreview(props) {
  return (
    <div className="message-preview">
      <div className="messages-container">
        <div className="message-app-name">
          <div>
            <i className="fa fa-flickr" aria-hidden="true" />
            &nbsp;{props.channelName}
          </div>
          <div>{`5 分钟前`}</div>
        </div>
        <div className="message-content">
          <div>{props.title}</div>
          <div dangerouslySetInnerHTML={{ __html: `<div>${props.content}</div>` }} />
        </div>
      </div>
    </div>
  );
}

export function MessagePreviewContent(props) {
  return (
    <Form className={`cl-form-readonly ant-form-middle`} layout="" labelCol={{ span:4 }} wrapperCol={{ span:20 }} style={{ marginTop:20 }}>
      <Form.Item label="消息名称">
        <span className="ant-form-text">{props.name}</span>
      </Form.Item>
      {
        props.title ? (
          <Form.Item label="消息标题">
            <span className="ant-form-text">{props.title}</span>
          </Form.Item>
        ) : null
      }
      <Form.Item label="消息内容">
        <p className="ant-form-text">{props.content}</p>
      </Form.Item>
      {/* <Info provider={props.provider} data={props.data} /> */}
    </Form>

  );
}
