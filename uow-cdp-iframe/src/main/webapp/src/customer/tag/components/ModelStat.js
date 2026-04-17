import React, { Component } from 'react';
import {  Row, Col, InputNumber } from "@convertlab/c-design"
import { Select } from "@convertlab/uilib"
import { getContentTags } from "../reducers/actions";
import connect from "react-redux/lib/connect/connect";
export const CONTENT_TAGS_ALL = '--不限--';

class ModelStat extends Component {
  componentDidMount() {
    this.props.getContentTags();
  }

  render() {
    const { name, type, contentTags } = this.props;

    return (
      <div className="">
        <Row>
          <Col span={4}>时间范围：</Col>
          <Col span={6}>
            <InputNumber/>
          </Col>
          <Col span={4}>天(最多支持300天)</Col>
        </Row>
        <Row className={"pd-top-10 "}>
          <Col span={4}>事件内容标签：</Col>
          <Col span={6}>
            <Select
              options={[{ name: CONTENT_TAGS_ALL }].concat(contentTags)}
              optionLabelKey="name"
            />
          </Col>
        </Row>
        <Row className={"pd-top-10 "}>
          <Col span={4}>标签描述：</Col>
          <Col span={6}>

          </Col>
        </Row>
      </div>
    );
  }
}

function mapStateToProps(state) {
  const {
    contentTags
  } = state;

  return {
    contentTags,
  };
}

const mapDispatchToProps = (dispatch, ownProps) => {
  return {
    getContentTags: () => dispatch(getContentTags()),
  };
};

export default connect(mapStateToProps, mapDispatchToProps)(ModelStat);