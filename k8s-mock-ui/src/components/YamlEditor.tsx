import React from 'react';
import Editor from '@monaco-editor/react';

interface Props {
  value: string;
  onChange: (v: string) => void;
  language?: 'json' | 'yaml';
  height?: number;
}

const YamlEditor: React.FC<Props> = ({ value, onChange, language = 'json', height = 300 }) => (
  <Editor
    height={height}
    language={language}
    value={value}
    onChange={(v) => onChange(v || '')}
    theme="vs-dark"
    options={{ minimap: { enabled: false }, fontSize: 13, lineNumbers: 'on', scrollBeyondLastLine: false, wordWrap: 'on' }}
  />
);

export default YamlEditor;
