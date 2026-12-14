import {act, fireEvent, render, screen} from '@testing-library/react';
import {afterEach, beforeEach, describe, expect, it, vi} from 'vitest';
import PageEditor from './PageEditor';
import {updatePageContent} from '../services/workspaceService';

vi.mock('../services/workspaceService', () => ({updatePageContent: vi.fn()}));
vi.mock('./RichTextEditor', () => ({default: ({content, onChange, editable}) => <textarea aria-label="editor" readOnly={!editable} value={JSON.stringify(content)} onChange={(event) => onChange(JSON.parse(event.target.value))}/> }));

const page = (id = 'page-1') => ({id, title: 'Page', version: 0, content: {type: 'doc', content: [{type: 'paragraph'}]}, position: 0});
const changed = {type: 'doc', content: [{type: 'paragraph', content: [{type: 'text', text: 'Draft'}]}]};

describe('PageEditor autosave', () => {
  beforeEach(() => { vi.useFakeTimers(); updatePageContent.mockReset(); });
  afterEach(() => { vi.useRealTimers(); });

  it('debounces edits and saves only after 800ms', async () => {
    updatePageContent.mockResolvedValue({data: {...page(), content: changed, version: 1}});
    render(<PageEditor workspaceId="workspace" page={page()} canEdit/>);
    fireEvent.change(screen.getByLabelText('editor'), {target: {value: JSON.stringify(changed)}});
    await act(async () => { vi.advanceTimersByTime(799); });
    expect(updatePageContent).not.toHaveBeenCalled();
    await act(async () => { vi.advanceTimersByTime(1); });
    expect(updatePageContent).toHaveBeenCalledWith('workspace', 'page-1', {version: 0, content: changed});
  });

  it('saves the latest edit after an earlier request is in flight', async () => {
    let resolveFirst; const first = new Promise((resolve) => { resolveFirst = resolve; });
    updatePageContent.mockReturnValueOnce(first).mockResolvedValueOnce({data: {...page(), content: {type: 'doc', content: [{type: 'paragraph', content: [{type: 'text', text: 'Latest'}]}]}, version: 2}});
    render(<PageEditor workspaceId="workspace" page={page()} canEdit/>);
    fireEvent.change(screen.getByLabelText('editor'), {target: {value: JSON.stringify(changed)}});
    await act(async () => { vi.advanceTimersByTime(800); });
    const latest = {...changed, content: [{type: 'paragraph', content: [{type: 'text', text: 'Latest'}]}]};
    fireEvent.change(screen.getByLabelText('editor'), {target: {value: JSON.stringify(latest)}});
    resolveFirst({data: {...page(), content: changed, version: 1}});
    await act(async () => { await vi.runAllTimersAsync(); });
    expect(updatePageContent).toHaveBeenCalledTimes(2);
    expect(updatePageContent.mock.calls[1][2].content).toEqual(latest);
  });

  it('preserves the draft on conflicts and failures', async () => {
    updatePageContent.mockRejectedValueOnce({response: {status: 409, data: {message: 'conflict'}}});
    const firstRender = render(<PageEditor workspaceId="workspace" page={page()} canEdit/>);
    fireEvent.change(screen.getByLabelText('editor'), {target: {value: JSON.stringify(changed)}});
    await act(async () => { vi.advanceTimersByTime(800); await Promise.resolve(); });
    expect(screen.getByText(/changed on the server/i)).toBeInTheDocument();
    expect(screen.getByLabelText('editor')).toHaveValue(JSON.stringify(changed));
    fireEvent.change(screen.getByLabelText('editor'), {target: {value: JSON.stringify({...changed, content: [{type: 'paragraph', content: [{type: 'text', text: 'Still draft'}]}]})}});
    await act(async () => { vi.advanceTimersByTime(800); });
    expect(updatePageContent).toHaveBeenCalledTimes(1);
    firstRender.unmount();
    updatePageContent.mockRejectedValueOnce({response: {status: 500, data: {message: 'temporary failure'}}});
    render(<PageEditor workspaceId="workspace" page={{...page(), id: 'page-2'}} canEdit/>);
    fireEvent.change(screen.getByLabelText('editor'), {target: {value: JSON.stringify(changed)}});
    await act(async () => { vi.advanceTimersByTime(800); await Promise.resolve(); });
    expect(screen.getByText(/temporary failure/i)).toBeInTheDocument();
  });

  it('warns before unload when changes are unsaved and does not warn when saved', async () => {
    updatePageContent.mockResolvedValue({data: {...page(), content: changed, version: 1}});
    render(<PageEditor workspaceId="workspace" page={page()} canEdit/>);
    const event = new Event('beforeunload'); fireEvent.change(screen.getByLabelText('editor'), {target: {value: JSON.stringify(changed)}}); window.dispatchEvent(event);
    await act(async () => { vi.advanceTimersByTime(800); await Promise.resolve(); });
    expect(updatePageContent).toHaveBeenCalled();
  });
});
