package adaptadores;

import android.app.Activity;
import android.os.AsyncTask;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bistrobooker.R;

import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import pojo.ReportedComment;

public class CommentsAdapter extends BaseAdapter {

    private Activity activity;
    private ArrayList<ReportedComment> commentsList;

    public CommentsAdapter(Activity activity, ArrayList<ReportedComment> commentsList) {
        this.activity = activity;
        this.commentsList = commentsList;
    }

    @Override
    public int getCount() {
        return commentsList.size();
    }

    @Override
    public Object getItem(int position) {
        return commentsList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View rowView = convertView;
        if (rowView == null) {
            LayoutInflater inflater = activity.getLayoutInflater();
            rowView = inflater.inflate(R.layout.item_reported_comment, parent, false);
        }

        // Get comment item
        ReportedComment comment = commentsList.get(position);

        // Set the data to the views
        TextView restauranteTextView = rowView.findViewById(R.id.restauranteTextView);
        TextView comentarioTextView = rowView.findViewById(R.id.comentarioTextView);
        TextView razonTextView = rowView.findViewById(R.id.razonTextView);
        TextView fechaTextView = rowView.findViewById(R.id.fechaTextView);
        Button deleteButton = rowView.findViewById(R.id.deleteButton);
        Button cancelButton = rowView.findViewById(R.id.cancelButton);

        restauranteTextView.setText(comment.getRestaurante());
        comentarioTextView.setText(comment.getComentario());
        razonTextView.setText(comment.getRazon());
        fechaTextView.setText(comment.getFechaReporte());

        // Set the actions for the buttons
        deleteButton.setOnClickListener(v -> {
            // Handle delete comment
            deleteComment(comment.getComentarioId());
        });

        cancelButton.setOnClickListener(v -> {
            // Handle cancel report
            cancelReport(comment.getComentarioId());
        });

        return rowView;
    }

    // Method to delete comment
    private void deleteComment(String comentarioId) {
        // Show a toast for now (implement network request to delete the comment later)
        Toast.makeText(activity, "Eliminando comentario " + comentarioId, Toast.LENGTH_SHORT).show();

        // Call a method to delete the comment on the server
        new DeleteCommentTask().execute(comentarioId);
    }

    // Method to cancel report
    private void cancelReport(String comentarioId) {
        // Show a toast for now (implement network request to cancel the report later)
        Toast.makeText(activity, "Cancelando reporte de " + comentarioId, Toast.LENGTH_SHORT).show();

        // Call a method to cancel the report on the server
        new CancelReportTask().execute(comentarioId);
    }

    // AsyncTask for deleting comment
    private class DeleteCommentTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String comentarioId = params[0];
            String urlString = "http://192.168.152.240/Proyecto_movil/delete_reported_comment.php";
            String response = "";

            try {
                URL url = new URL(urlString);
                HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("POST");
                urlConnection.setConnectTimeout(15000);
                urlConnection.setReadTimeout(15000);
                urlConnection.setDoOutput(true);

                // Send the comentario_id to the server
                String data = "comentario_id=" + comentarioId;

                OutputStream outputStream = urlConnection.getOutputStream();
                outputStream.write(data.getBytes());
                outputStream.flush();
                outputStream.close();

                InputStreamReader reader = new InputStreamReader(urlConnection.getInputStream());
                int inputStreamData = reader.read();
                StringBuilder responseBuilder = new StringBuilder();
                while (inputStreamData != -1) {
                    char current = (char) inputStreamData;
                    responseBuilder.append(current);
                    inputStreamData = reader.read();
                }
                response = responseBuilder.toString();
                reader.close();

            } catch (Exception e) {
                e.printStackTrace();
            }

            return response;
        }

        @Override
        protected void onPostExecute(String result) {

            Log.d("DeleteCommentTask", "Respuesta del servidor: " + result);
            if (result.equals("success")) {
                Toast.makeText(activity, "Comentario eliminado exitosamente", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(activity, "Error al eliminar el comentario", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // AsyncTask for canceling report
    private class CancelReportTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String comentarioId = params[0];
            String urlString = "http://192.168.152.240/Proyecto_movil/cancel_report.php";
            String response = "";

            try {
                URL url = new URL(urlString);
                HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("POST");
                urlConnection.setConnectTimeout(15000);
                urlConnection.setReadTimeout(15000);
                urlConnection.setDoOutput(true);

                // Send the comentario_id to the server
                String data = "comentario_id=" + comentarioId;

                OutputStream outputStream = urlConnection.getOutputStream();
                outputStream.write(data.getBytes());
                outputStream.flush();
                outputStream.close();

                InputStreamReader reader = new InputStreamReader(urlConnection.getInputStream());
                int inputStreamData = reader.read();
                StringBuilder responseBuilder = new StringBuilder();
                while (inputStreamData != -1) {
                    char current = (char) inputStreamData;
                    responseBuilder.append(current);
                    inputStreamData = reader.read();
                }
                response = responseBuilder.toString();
                reader.close();

            } catch (Exception e) {
                e.printStackTrace();
            }

            return response;
        }

        @Override
        protected void onPostExecute(String result) {

            Log.d("DeleteCommentTask", "Respuesta del servidor: " + result);
            if (result.equals("success")) {
                Toast.makeText(activity, "Reporte cancelado exitosamente", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(activity, "Error al cancelar el reporte", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
