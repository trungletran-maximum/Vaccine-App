package com.example.vaccineapp.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.vaccineapp.R;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private List<Message> messageList;

    public ChatAdapter(List<Message> messageList) {
        this.messageList = messageList;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        Message msg = messageList.get(position);
        if (msg.isUser()) {
            holder.tvMessageUser.setVisibility(View.VISIBLE);
            holder.tvMessageBot.setVisibility(View.GONE);
            holder.tvMessageUser.setText(msg.getText());
        } else {
            holder.tvMessageUser.setVisibility(View.GONE);
            holder.tvMessageBot.setVisibility(View.VISIBLE);
            holder.tvMessageBot.setText(msg.getText());
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessageUser, tvMessageBot;
        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessageUser = itemView.findViewById(R.id.tvMessageUser);
            tvMessageBot = itemView.findViewById(R.id.tvMessageBot);
        }
    }
}
