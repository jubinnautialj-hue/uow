/**
 * Created by huangling on 5/7/2017.
 */

import { common, MainMenu, util } from '@convertlab/ui-common';
import { Modal, NavMenu } from '@convertlab/uilib';
import { Alert, Row, Spin, Layout } from '@convertlab/c-design';
import React from 'react';
import { connect } from 'react-redux';
import { getChannelStatus, queryChannels } from '../actions/email';
import {
  CHANNELS_MAP,
  Dialogs,
  DIALOG_TYPE,
  SET_APPLIED,
  SET_AVAILABLE,
  MENUS,
} from '../constants/index';
import Init from './Init';

const settingMode = util.getUrlParam('mode') === 'setting';

const { actions: userActions } = common.reduxUser;
const { actions: groupActions } = common.reduxGroup;

class EmailList extends React.Component {
  constructor(props) {
    super(props);
    this.state = {
      loading: true,
      showNewDialog: false,
    };
  }

  componentDidMount() {
    const { fetchUser, fetchGroups, setEmailAvailable, setApplied } = this.props;
    fetchUser();
    getChannelStatus().then((data) => {
      if (data.error) {
        this.setState({ error: data.error });
      } else {
        setApplied(data.status !== 'none');

        setEmailAvailable(data.status == 'active');
      }
      this.setState({ loading: false });
    });

    queryChannels().then((data) => {
      data.forEach((d) => {
        CHANNELS_MAP[d.id] = d;
      });
    });
    fetchGroups();
  }

  renderDialog(type, args = {}) {
    const { closeDialog, router } = this.props;
    args.router = router;
    const onClose = () => {
      if (args.onClose) {
        args.onClose();
      }
      closeDialog();
    };

    let DialogComp = Dialogs[type];
    switch (type) {
      case DIALOG_TYPE.DEFAULT:
        return this.renderDefaultDialog(args, onClose);
    }

    if (DialogComp) {
      return <DialogComp {...args} onClose={onClose} />;
    }
  }

  renderDefaultDialog = (args, onClose) => {
    const { title, message, onOk } = args;
    return (
      <Modal title={title} onOk={onOk} onCancel={onClose} okText="确定" cancelText="取消">
        <Row>{message}</Row>
      </Modal>
    );
  };

  render() {
    const { user, dialog, children, applied, available, domain, router } = this.props;
    const { showNewDialog, loading } = this.state;
    if (loading) {
      return <Spin />;
    }

    const {
      location: { pathname },
    } = router;

    if (!applied && pathname !== '/settings') {
      return (
        <Layout>
          <Layout.Header>
            <MainMenu />
          </Layout.Header>
          <Layout>
            <Layout.Content>
              <Init goSetting={() => router.push('/settings')} />
            </Layout.Content>
          </Layout>
        </Layout>
      );
    }

    const selectedKey = MENUS.find((menu) => pathname.indexOf(menu.key) > -1)?.key || MENUS[0].key;

    const noHeader = /(template|sendPreview|preview)($|\/)/.test(pathname);

    return (
      <Layout>
        <Layout.Header>
          {user.type == 'trial' && domain && (
            <Alert
              banner
              className="cl-help"
              message={
                <span className="cl-help">
                  {`当前邮件发信域名（${domain}）为系统默认域名，如需开通企业专属发信域名的通道`}
                  <a href="http://h.convertlab.com/hc/kb/article/148242/">点击了解详情</a>
                </span>
              }
            />
          )}
          {!available && (
            <Alert
              banner
              message={
                <span>
                  只有发信域名相关配置都通过验证方可使用电子邮件功能，点击查看
                  <a onClick={() => router.push('/settings')}>发信域名设置</a>
                </span>
              }
            />
          )}
          {!noHeader && <MainMenu />}
          {!settingMode && !noHeader && (
            <NavMenu
              menus={MENUS}
              selectedKey={selectedKey}
              onSelectKey={(key) => {
                if (router.location.pathname.indexOf(key) == -1) {
                  router.push(key);
                }
              }}
            />
          )}
        </Layout.Header>
        <Layout>{children}</Layout>
        {showNewDialog && this.renderNewSMS()}
        {this.renderDialog(dialog.dialogType, dialog.args)}
      </Layout>
    );
  }
}

const mapStateToProps = (state) => ({
  groups: state.groups,
  dialog: state.dialog,
  applied: state.email.applied,
  available: state.email.available,
  domain: state.email.domain,
});

const mapDispatchProps = (dispatch) => ({
  fetchUser: () => dispatch(userActions.fetch()),
  fetchGroups: () => dispatch(groupActions.fetchGroups()),
  closeDialog: () => dispatch({ type: DIALOG_TYPE.SET_DIALOG, dialogType: '' }),
  setEmailAvailable: (available) => dispatch({ type: SET_AVAILABLE, available }),
  setApplied: (applied) => dispatch({ type: SET_APPLIED, applied }),
});

export default connect(mapStateToProps, mapDispatchProps)(EmailList);
