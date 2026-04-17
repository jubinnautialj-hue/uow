import React from 'react';
import { NavMenu } from '@convertlab/uilib';

export default class SubMenu extends React.Component {
    componentWillMount() {
        const {
            location: { pathname },
        } = this.props;
        this.state = {
            activeKey: pathname,
        };
    }

    componentWillReceiveProps(nextProps) {
        const {
            location: { pathname },
        } = nextProps;
        const currentpathname = this.props.location.pathname;
        if (currentpathname != pathname) {
            this.setState({ activeKey: pathname });
        }
    }

    onSelectItem = (data) => {
        const { router } = this.props;
        router.push(`channel/${data}`);
    };

    render() {
        const { children, location, menus } = this.props;
        const { activeKey = '' } = this.state;
        return (
            <NavMenu
                menus={menus}
                selectedKey={activeKey.split('/')[2]}
                onSelectKey={this.onSelectItem}
                expandContent={children}
            />
        );
    }
}
