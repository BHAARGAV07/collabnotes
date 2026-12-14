import {useEffect} from 'react';
import {EditorContent, useEditor} from '@tiptap/react';
import StarterKit from '@tiptap/starter-kit';
import Underline from '@tiptap/extension-underline';
import Link from '@tiptap/extension-link';
import Placeholder from '@tiptap/extension-placeholder';
import EditorToolbar from './EditorToolbar';

export default function RichTextEditor({content, editable = true, onChange}) {
  const editor = useEditor({
    extensions: [StarterKit.configure({link: false}), Underline, Link.configure({openOnClick: false, autolink: false, protocols: ['http', 'https'], HTMLAttributes: {target: '_blank', rel: 'noopener noreferrer'}}), Placeholder.configure({placeholder: 'Start writing…'})],
    content,
    editable,
    immediatelyRender: false,
    onUpdate: ({editor: current}) => onChange?.(current.getJSON()),
    editorProps: {attributes: {class: 'min-h-80 px-5 py-4 text-slate-100 outline-none'}}
  });

  useEffect(() => { editor?.setEditable(editable); }, [editor, editable]);
  return <div className="overflow-hidden rounded-2xl border border-slate-800 bg-slate-900"><EditorToolbar editor={editor} editable={editable}/><EditorContent editor={editor}/></div>;
}
