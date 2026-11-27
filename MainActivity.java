package com.example.presencemonitor;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final String CHANNEL="presence_log";
    private EditText nameInput, phoneInput, noteInput;
    private TextView historyView, countView;
    private String selectedStatus="En ligne";
    private SharedPreferences prefs;
    private final ArrayList<String> entries=new ArrayList<>();
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("presence_data",MODE_PRIVATE);loadEntries();createChannel();buildScreen();}
    private TextView label(String s,int size,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xFF172B25);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout.LayoutParams lp(int h){return new LinearLayout.LayoutParams(-1,h<0?h:dp(h));}
    private EditText field(String hint,int type){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setTextSize(16);e.setInputType(type);e.setPadding(dp(12),dp(7),dp(12),dp(7));return e;}
    private void buildScreen(){
        ScrollView scroll=new ScrollView(this);LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(18),dp(16),dp(18),dp(20));page.setBackgroundColor(0xFFF5F8F6);
        TextView title=label("WhatsApp Presence Monitor",23,true);title.setTextColor(0xFF075E45);page.addView(title,lp(-2));page.addView(label("Carnet d’observations manuelles",14,false),lp(-2));
        TextView warning=label("Important : cette application ne détecte pas automatiquement le statut WhatsApp. Elle enregistre uniquement ce que tu observes et saisis toi-même.",13,false);warning.setPadding(dp(12),dp(12),dp(12),dp(12));warning.setBackgroundColor(0xFFE4F1EA);page.addView(warning,lp(-2));
        page.addView(label("Nom du contact",15,true),lp(-2));nameInput=field("Ex. Jean",android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);page.addView(nameInput,lp(54));
        page.addView(label("Numéro camerounais",15,true),lp(-2));phoneInput=field("+237 6XX XXX XXX",android.text.InputType.TYPE_CLASS_PHONE);page.addView(phoneInput,lp(54));
        page.addView(label("Observation",15,true),lp(-2));RadioGroup group=new RadioGroup(this);group.setOrientation(RadioGroup.HORIZONTAL);for(String s:new String[]{"En ligne","Hors ligne","Non visible"}){RadioButton r=new RadioButton(this);r.setText(s);r.setTextSize(12);r.setId(View.generateViewId());group.addView(r);if(s.equals(selectedStatus))r.setChecked(true);}group.setOnCheckedChangeListener((g,id)->{RadioButton r=g.findViewById(id);if(r!=null)selectedStatus=r.getText().toString();});page.addView(group,lp(-2));
        page.addView(label("Note (facultatif)",15,true),lp(-2));noteInput=field("Ajouter un commentaire…",android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);noteInput.setSingleLine(false);page.addView(noteInput,lp(58));
        Button save=new Button(this);save.setText("ENREGISTRER L’OBSERVATION");save.setTextColor(0xFFFFFFFF);save.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF087F5B));page.addView(save,lp(54));save.setOnClickListener(v->saveObservation());
        LinearLayout actions=new LinearLayout(this);Button export=new Button(this);export.setText("Exporter CSV");Button clear=new Button(this);clear.setText("Effacer l’historique");actions.addView(export,new LinearLayout.LayoutParams(0,dp(50),1));actions.addView(clear,new LinearLayout.LayoutParams(0,dp(50),1));page.addView(actions,lp(-2));export.setOnClickListener(v->exportCsv());clear.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Effacer l’historique ?").setMessage("Toutes les observations enregistrées sur ce téléphone seront supprimées.").setNegativeButton("Annuler",null).setPositiveButton("Effacer",(d,w)->{entries.clear();prefs.edit().remove("entries").apply();refreshHistory();}).show());
        countView=label("",14,true);page.addView(countView,lp(38));historyView=label("",14,false);historyView.setPadding(dp(12),dp(8),dp(12),dp(8));historyView.setBackgroundColor(0xFFFFFFFF);page.addView(historyView,lp(-2));TextView footer=label("Données conservées localement sur cet appareil. Aucun compte WhatsApp ni mot de passe n’est demandé.",12,false);page.addView(footer,lp(-2));scroll.addView(page);setContentView(scroll);refreshHistory();
    }
    private String normalizePhone(String raw){String d=raw.replaceAll("[^0-9]","");if(d.startsWith("237"))d=d.substring(3);if(d.length()!=9||!d.startsWith("6"))return null;return "+237"+d;}
    private void saveObservation(){String name=nameInput.getText().toString().trim(),phone=normalizePhone(phoneInput.getText().toString()),note=noteInput.getText().toString().trim();if(name.isEmpty()){nameInput.setError("Saisis le nom du contact");return;}if(phone==null){phoneInput.setError("Format : +237 suivi de 9 chiffres commençant par 6");return;}String date=new SimpleDateFormat("dd/MM/yyyy HH:mm:ss",Locale.getDefault()).format(new Date());entries.add(0,date+" | "+name.replace("|"," ")+" | "+phone+" | "+selectedStatus+" | "+note.replace("|","/"));persistEntries();refreshHistory();noteInput.setText("");sendNotification(name,selectedStatus);Toast.makeText(this,"Observation enregistrée",Toast.LENGTH_SHORT).show();}
    private void loadEntries(){String s=prefs.getString("entries","");if(!s.isEmpty())entries.addAll(Arrays.asList(s.split("\n")));}
    private void persistEntries(){StringBuilder b=new StringBuilder();for(String e:entries){if(b.length()>0)b.append("\n");b.append(e);}prefs.edit().putString("entries",b.toString()).apply();}
    private void refreshHistory(){if(historyView==null)return;countView.setText("Historique — "+entries.size()+" observation(s)");if(entries.isEmpty()){historyView.setText("Aucune observation pour le moment.");return;}StringBuilder b=new StringBuilder();for(int i=0;i<Math.min(entries.size(),80);i++)b.append("• ").append(entries.get(i).replace(" | ","\n   ")).append("\n\n");if(entries.size()>80)b.append("… ").append(entries.size()-80).append(" ancienne(s) observation(s) non affichée(s).");historyView.setText(b.toString());}
    private void createChannel(){if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(CHANNEL,"Observations enregistrées",NotificationManager.IMPORTANCE_DEFAULT);c.setDescription("Confirmation d’enregistrement manuel.");getSystemService(NotificationManager.class).createNotificationChannel(c);}}
    private void sendNotification(String name,String status){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},41);return;}Intent i=new Intent(this,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(this,0,i,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));Notification.Builder n=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);n.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Observation enregistrée").setContentText(name+" : "+status).setAutoCancel(true).setContentIntent(pi);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).notify((int)(System.currentTimeMillis()%100000),n.build());}
    private void exportCsv(){if(entries.isEmpty()){Toast.makeText(this,"Aucune donnée à exporter",Toast.LENGTH_SHORT).show();return;}Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/csv");i.putExtra(Intent.EXTRA_TITLE,"observations_whatsapp.csv");startActivityForResult(i,77);}
    @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);if(r==77&&result==RESULT_OK&&data!=null){try{StringBuilder csv=new StringBuilder("Date;Contact;Numero;Observation;Note\n");for(String e:entries)csv.append(e.replace(" | ",";")).append("\n");try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData())){out.write(csv.toString().getBytes("UTF-8"));}Toast.makeText(this,"Export CSV terminé",Toast.LENGTH_LONG).show();}catch(Exception ex){Toast.makeText(this,"Erreur pendant l’export",Toast.LENGTH_LONG).show();}}}
}
