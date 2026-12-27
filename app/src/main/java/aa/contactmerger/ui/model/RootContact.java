package aa.contactmerger.ui.model;

import java.util.ArrayList;
import java.util.List;

public class RootContact extends MergeContact {

    public String sortName = "";

    public ArrayList<MergeContact> contacts = new ArrayList<MergeContact>(2);

    public RootContact() {
        super();
        root = this;
    }

    /**
     * Remove an entry whose contact no longer exists. When it is the root of a
     * group, the first remaining contact takes its place, so that the others
     * can still be merged. A group left with a single contact is removed.
     */
    public static void removeMissing(List<MergeContact> model, int position) {
        MergeContact missing = model.remove(position);
        RootContact root = missing.root;
        if (missing != root) {
            root.contacts.remove(missing);
            if (root.contacts.isEmpty()) model.remove(root);
            return;
        }
        model.removeAll(root.contacts);
        if (root.contacts.size() < 2) return;

        RootContact next = new RootContact();
        next.id = root.contacts.get(0).id;
        next.sortName = root.sortName;
        for (MergeContact c : root.contacts.subList(1, root.contacts.size())) {
            c.root = next;
            next.contacts.add(c);
        }
        model.add(position, next);
        model.addAll(position + 1, next.contacts);
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (int) (id ^ (id >>> 32));
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        RootContact other = (RootContact) obj;
        if (id != other.id)
            return false;
        return true;
    }

}
