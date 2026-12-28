package org.lineageos.tv.launcher.fop.adapter;

import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.jetbrains.annotations.NotNull;

public class TVPhotoAdapter extends RecyclerView.Adapter<TVPhotoAdapter.viewHolder> {


    @NonNull
    @Override
    public @NotNull viewHolder onCreateViewHolder(@NonNull @NotNull ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull @NotNull TVPhotoAdapter.viewHolder holder, int position) {

    }

    @Override
    public int getItemCount() {
        return 0;
    }

    static class viewHolder extends RecyclerView.ViewHolder {

        public viewHolder(@NonNull @NotNull View itemView) {
            super(itemView);
        }
    }
}
