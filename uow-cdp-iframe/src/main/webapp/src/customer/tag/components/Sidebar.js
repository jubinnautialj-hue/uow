import './Sidebar.less';
import React from 'react';
import { connect } from 'react-redux';
import { Row, Col, message, Icon } from 'antd';
import { create_group, rename_group, delete_group } from '../reducers/actions';
var { guid } = require('@convertlab/ui-common').util;

class Sidebar extends React.Component {
  componentWillMount() {
    this.state = {
      current: 'ALL',
    };
  }

  onSelectPanel = (key) => {
    this.setState({ current: key });
  };

  render() {
    return (
      <div className="sidebar">
        <div className="collapse">
          <div className="collapse-item">
            <div className="collapse-header">
              <Row type="flex" justify="space-between">
                <Col className="header-left">全部</Col>
                <Col className="header-right">
                  <a>
                    <Icon type="plus" />
                  </a>
                  <a>
                    <Icon type="edit" />
                  </a>
                  <a>
                    <Icon type="close" />
                  </a>
                  <a>
                    <Icon type="down" />
                  </a>
                </Col>
              </Row>
            </div>
            <div className="collapse-content">
              <div className="collapse-content-box"></div>
            </div>
          </div>
        </div>

        <div className="collapse">
          <div className="collapse-item">
            <div className="collapse-header">
              <Row type="flex" justify="space-between">
                <Col className="header-left">未分组</Col>
                <Col className="header-right">
                  <a>
                    <Icon type="plus" />
                  </a>
                  <a>
                    <Icon type="edit" />
                  </a>
                  <a>
                    <Icon type="close" />
                  </a>
                  <a>
                    <Icon type="down" />
                  </a>
                </Col>
              </Row>
            </div>
            <div className="collapse-content">
              <div className="collapse-content-box"></div>
            </div>
          </div>
        </div>
      </div>
    );
  }
}

function mapStateToProps(state) {
  const { defaultSelectedKeys, items, rights } = state;
  return {
    defaultSelectedKeys,
    items,
    rights,
  };
}
const mapDispatchToProps = (dispatch) => {
  return {
    create_group: (name) => {
      dispatch(create_group(guid(), name));
    },
    rename_group: (id, name) => {
      dispatch(rename_group(id, name));
    },
    group_delete: (id) => {
      dispatch(delete_group(id));
    },
  };
};
export default connect(mapStateToProps, mapDispatchToProps)(Sidebar);
