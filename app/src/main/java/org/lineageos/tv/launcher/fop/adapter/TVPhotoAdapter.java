package org.lineageos.tv.launcher.fop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.jetbrains.annotations.NotNull;
import org.lineageos.tv.launcher.R;
import org.lineageos.tv.launcher.fop.interfaces.fopListViewClick;
import org.lineageos.tv.launcher.fop.objects.TVThumbnail;

import java.util.List;

public class TVPhotoAdapter extends RecyclerView.Adapter<TVPhotoAdapter.viewHolder> {
    // list to hold our items
    private List<TVThumbnail> thumbs;

    public TVPhotoAdapter(List<TVThumbnail> bruh){
        this.thumbs = bruh;
    }

    private fopListViewClick listen;
    public void setClickListener(fopListViewClick oof){
        this.listen = oof;
    }


    @NonNull
    @Override
    public @NotNull viewHolder onCreateViewHolder(@NonNull @NotNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.tv_thumbnail, parent, false);
        int size = parent.getContext().getResources().getInteger(R.integer.fox_thumbnailsize);
        v.setLayoutParams(new ViewGroup.LayoutParams(size, size));
        v.requestLayout();
        return new viewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull @NotNull TVPhotoAdapter.viewHolder holder, int position) {
        TVThumbnail blah = this.thumbs.get(position);
        holder.dank.setImageBitmap(blah.getImg());
        // register a focus change listener
        holder.dank.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                float scale = hasFocus ? 1.12f : 1.0f;
                v.animate()
                        .scaleY(scale)
                        .scaleX(scale)
                        .setDuration(170)
                        .start();
            }
        });
        // also set the click listener for this
        holder.dank.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listen.onItemClick(v, holder.getAbsoluteAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return this.thumbs.size();
    }

    static class viewHolder extends RecyclerView.ViewHolder {
        ImageView dank;
        public viewHolder(@NonNull @NotNull View itemView) {
            super(itemView);
            this.dank = itemView.findViewById(R.id.tvThumb);
        }
    }
}
