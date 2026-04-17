import React from 'react';
import PropTypes from 'prop-types';
import {MainMenu} from '@convertlab/ui-common';
import {Layout} from '@convertlab/c-design';

// import SubMenu from './SubMenu';

function Header({children,

...
props
})
{
    return (
        < Layout >
        < Layout.Header >
        < MainMenu
    title = {props.title
}
    />
    {/* <SubMenu {...props} /> */
    }
<
    /Layout.Header>
    {
        children
    }
<
    /Layout>
)
    ;
}

Header.propTypes = {
    children: PropTypes.element,
};

export default Header;
