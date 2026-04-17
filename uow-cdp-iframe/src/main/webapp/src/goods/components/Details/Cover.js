import React, { Component } from 'react';
import { Card, Popconfirm, Button } from '@convertlab/c-design';
import { CheckImgExists } from '../../constants';
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

export default class Cover extends Component {
  componentWillMount() {
    this.state = {
      hasImage: false,
      showDelete: false,
    };

    this.checkCoverImage(this.props);
  }

  componentWillReceiveProps(nextProps) {
    this.checkCoverImage(nextProps);
  }

  checkCoverImage = (props) => {
    const { itemData = [] } = props;
    let imgItem = itemData.find((item) => item.key === 'img');
    if (imgItem && imgItem.value)
      CheckImgExists(
        imgItem && imgItem.value,
        () => this.setState({ hasImage: true }),
        () => this.setState({ hasImage: false })
      );
  };

  render() {
    const { showDelete } = this.state;
    const { itemData = [], onDelete, rights } = this.props;
    let nameItem = itemData.find((item) => item.key === 'name');
    let uuidItem = itemData.find((item) => item.key === 'uuid');
    let imgItem = itemData.find((item) => item.key === 'img');
    let imgUrl = this.state.hasImage ? imgItem.value : '/img/img_shangpin.jpg';

    return (
      <Card
        className={
          showDelete ? 'cover-container cl-section-card active' : 'cover-container cl-section-card'
        }
      >
        <div className="container-top">
          {rights('goods.goods.delete') && (
            <Popconfirm
              title={`请确认是否删除该${GOODS_DISPLAY.name}？`}
              onConfirm={onDelete}
              onVisibleChange={(visible) => {
                this.setState({
                  showDelete: visible,
                });
              }}
            >
              <Button type="link" danger icon="delete" />
            </Popconfirm>
          )}
        </div>
        <div className="container-bottom">
          <p className="cover-name f-toe" title={nameItem && nameItem.value}>
            {nameItem && nameItem.value}
          </p>
          <div className="cover-code">唯一识别码：{uuidItem && uuidItem.value}</div>
        </div>
        <div className="cover-img">
          <img src={imgUrl} alt="" />
        </div>
      </Card>
    );
  }
}
