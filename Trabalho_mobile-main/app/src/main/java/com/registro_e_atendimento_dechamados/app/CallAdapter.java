package com.registro_e_atendimento_dechamados.app;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.registro_e_atendimento_dechamados.app.data.Call;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CallAdapter extends RecyclerView.Adapter<CallAdapter.CallViewHolder> {

    private final Context context;
    private List<Call> calls;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Call call);
    }

    public CallAdapter(Context context, OnItemClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setCalls(List<Call> calls) {
        this.calls = calls;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CallViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_call, parent, false);
        return new CallViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CallViewHolder holder, int position) {
        if (calls != null) {
            Call call = calls.get(position);
            holder.tvItemTitle.setText(call.getTitle());

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            holder.tvItemDate.setText(sdf.format(new Date(call.getDate())));
            holder.tvItemLocation.setText(call.getLocation());
            holder.tvItemType.setText(call.getType());
            holder.tvItemStatus.setText(call.getStatus());

            if (call.getImageUrl() != null && !call.getImageUrl().isEmpty()) {
                Glide.with(context).load(call.getImageUrl()).into(holder.ivItemImage);
            } else if (call.getImagePath() != null && !call.getImagePath().isEmpty()) {
                holder.ivItemImage.setImageURI(Uri.parse(call.getImagePath()));
            } else {
                holder.ivItemImage.setImageResource(R.drawable.ic_launcher);
            }

            GradientDrawable drawable = (GradientDrawable) holder.viewStatusColor.getBackground().mutate();
            int color;
            switch (call.getStatus()) {
                case "Em Atendimento":
                    color = ContextCompat.getColor(context, R.color.status_handling);
                    break;
                case "Concluído":
                    color = ContextCompat.getColor(context, R.color.status_completed);
                    break;
                default:
                    color = ContextCompat.getColor(context, R.color.status_open);
                    break;
            }
            drawable.setColor(color);

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(call);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return calls != null ? calls.size() : 0;
    }

    static class CallViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemTitle, tvItemDate, tvItemLocation, tvItemType, tvItemStatus;
        ImageView ivItemImage;
        View viewStatusColor;

        public CallViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemTitle = itemView.findViewById(R.id.tvItemTitle);
            tvItemDate = itemView.findViewById(R.id.tvItemDate);
            tvItemLocation = itemView.findViewById(R.id.tvItemLocation);
            tvItemType = itemView.findViewById(R.id.tvItemType);
            tvItemStatus = itemView.findViewById(R.id.tvItemStatus);
            ivItemImage = itemView.findViewById(R.id.ivItemImage);
            viewStatusColor = itemView.findViewById(R.id.viewStatusColor);
        }
    }
}
