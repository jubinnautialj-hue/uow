import React from 'react';
import ModelList from './ModelList';
class Channel extends React.Component {
    render() {
        return <ModelList {...this.props} />;
    }
}

export default Channel;
