import {fireEvent, render, screen} from '@testing-library/react';
import {describe, expect, it, vi} from 'vitest';
import PageTree from './PageTree';

const pages = [
  {id: 'root', title: 'Root', parentId: null, position: 0},
  {id: 'child', title: 'Child', parentId: 'root', position: 0},
  {id: 'grandchild', title: 'Grandchild', parentId: 'child', position: 0},
];

describe('PageTree', () => {
  it('renders nested pages, expands and collapses, and selects a page', () => {
    const onSelect = vi.fn();
    render(<PageTree pages={pages} selectedPageId="root" canEdit={false} onSelect={onSelect}/>);
    expect(screen.getByText('Root')).toBeInTheDocument();
    expect(screen.getByText('Child')).toBeInTheDocument();
    expect(screen.getByText('Grandchild')).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', {name: 'Collapse Root'}));
    expect(screen.queryByText('Child')).not.toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', {name: 'Expand Root'}));
    fireEvent.click(screen.getByText('Grandchild'));
    expect(onSelect).toHaveBeenCalledWith('grandchild');
  });
});
