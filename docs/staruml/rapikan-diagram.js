// Merapikan tata letak Class Diagram setelah buat-diagram.js, lalu ekspor ulang PNG.
(async () => {
  const folder = 'D:/PBO/MiniProject2/SIBengkel02/docs/staruml/';
  const cd = app.repository.select('@UMLClassDiagram').find(d => d.name === 'Class Diagram SIBengkel');
  const view = nama => cd.ownedViews.find(v => v.model && v.model.name === nama && v instanceof type.NodeView);
  const pindah = (nama, x, y) => { const v = view(nama); app.engine.setProperty(v, 'left', x); app.engine.setProperty(v, 'top', y); };
  pindah('Petugas', 380, 700);
  pindah('ModelFactory', 1000, 520);
  const dao = view('Dao<T>');
  app.engine.setProperty(dao, 'stereotypeDisplay', 'label');
  app.engine.setProperty(dao, 'suppressAttributes', true);
  app.engine.setProperty(dao, 'left', 60);
  app.engine.setProperty(dao, 'top', 760);
  app.diagrams.setCurrentDiagram(cd);
  app.diagrams.repaint();
  await new Promise(r => setTimeout(r, 500));
  for (const g of app.repository.select('@Diagram').filter(d => d.name !== 'Main')) {
    await app.commands.execute('project:export-diagram-to-png', g, folder + (g instanceof type.ERDDiagram ? 'erd.png' : 'class-diagram.png'));
  }
  await app.project.save(folder + 'SIBengkel.mdj');
  return 'rapi';
})().then(console.log, console.error);
