import React from 'react';
import { Input, Button } from '@convertlab/c-design';
import './DictionaryEditor.less';

export default class DictionaryEditor extends React.Component {
	constructor(props) {
		super(props);
		this.state = {
			entries: Object.entries(props.value)
		};
	}
	render() {
		return <div className="dictionary-editor">
			{
				this.state.entries.map((entry, i) => {
					var [key, value] = entry;
					return <div className="dictionary-editor-entry">
						<Input value={key} placeholder="键"
							onChange={e => {
								entry[0] = e.target.value;
								this.setState(this.state);
								this.props.onChange(Object.fromEntries(this.state.entries));
							}}
						/>
						:
						<Input value={value} placeholder="值"
							onChange={e => {
								entry[1] = e.target.value;
								this.setState(this.state);
								this.props.onChange(Object.fromEntries(this.state.entries));
							}}
						/>
						<Button type="link" icon="delete" danger
							onClick={() => {
								this.state.entries.splice(i, 1);
								this.setState(this.state);
								this.props.onChange(Object.fromEntries(this.state.entries));
							}}
						/>
					</div>;
				})
			}
			<Button type="link" icon="plus-circle" primary
				onClick={() => {
					this.state.entries.push(['', '']);
					this.setState(this.state);
				}}
			>添加</Button>
		</div>;
	}
}
